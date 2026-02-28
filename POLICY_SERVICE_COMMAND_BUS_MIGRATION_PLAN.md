# Policy-Service Command Bus Migration Plan

## Current Status

### Issues Identified
1. ✅ **RestTemplate Bean Missing** - FIXED
2. ❌ **Micronaut ApplicationContext Dependency** - REQUIRES MIGRATION

### Error Details
```
No qualifying bean of type 'io.micronaut.context.ApplicationContext' available
```

**Location**: [`PolicyRegistry`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/adapters/bus/PolicyRegistry.java:9)

---

## Root Cause Analysis

### Dependency Chain
```
PolicyCommandBus (Spring @Component)
    └── PolicyRegistry (Spring @Component)
            └── Registry (command-bus module)
                    └── io.micronaut.context.ApplicationContext ❌
                    └── io.micronaut.inject.BeanDefinition ❌
                    └── io.micronaut.core.reflect.GenericTypeUtils ❌
```

### Affected Files

#### command-bus Module (Shared Library)
1. [`Registry.java`](command-bus/src/main/java/pl/altkom/asc/lab/micronaut/poc/command/bus/Registry.java) - Uses Micronaut ApplicationContext
2. [`CommandProvider.java`](command-bus/src/main/java/pl/altkom/asc/lab/micronaut/poc/command/bus/CommandProvider.java) - Uses Micronaut ApplicationContext
3. [`QueryProvider.java`](command-bus/src/main/java/pl/altkom/asc/lab/micronaut/poc/command/bus/QueryProvider.java) - Uses Micronaut ApplicationContext
4. [`MicronautCommandBus.java`](command-bus/src/main/java/pl/altkom/asc/lab/micronaut/poc/command/bus/MicronautCommandBus.java) - Name implies Micronaut-specific

#### policy-service Module
5. [`PolicyRegistry.java`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/adapters/bus/PolicyRegistry.java) - Extends Registry
6. [`PolicyCommandBus.java`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/adapters/bus/PolicyCommandBus.java) - Extends MicronautCommandBus

---

## Migration Strategy

### Option 1: Create Spring-Compatible Command Bus (RECOMMENDED)

Create parallel Spring implementations in the command-bus module while maintaining backward compatibility.

#### New Files to Create

1. **`SpringRegistry.java`** - Spring version of Registry
   ```java
   public class SpringRegistry {
       private final org.springframework.context.ApplicationContext applicationContext;
       // Use Spring's ResolvableType for generic resolution
       // Use Spring's bean discovery mechanisms
   }
   ```

2. **`SpringCommandProvider.java`** - Spring version of CommandProvider
   ```java
   class SpringCommandProvider<H extends CommandHandler<?, ?>> {
       private final org.springframework.context.ApplicationContext applicationContext;
       H get() {
           return applicationContext.getBean(type);
       }
   }
   ```

3. **`SpringQueryProvider.java`** - Spring version of QueryProvider
   ```java
   class SpringQueryProvider<H extends QueryHandler<?, ?>> {
       private final org.springframework.context.ApplicationContext applicationContext;
       H get() {
           return applicationContext.getBean(type);
       }
   }
   ```

4. **`SpringCommandBus.java`** - Spring version of MicronautCommandBus
   ```java
   public class SpringCommandBus implements CommandBus {
       private final SpringRegistry registry;
       // Same logic as MicronautCommandBus
   }
   ```

#### Files to Modify

1. **`PolicyRegistry.java`** - Change to extend SpringRegistry
   ```java
   @Component
   public class PolicyRegistry extends SpringRegistry {
       public PolicyRegistry(org.springframework.context.ApplicationContext applicationContext) {
           super(applicationContext);
       }
   }
   ```

2. **`PolicyCommandBus.java`** - Change to extend SpringCommandBus
   ```java
   @Component
   public class PolicyCommandBus extends SpringCommandBus {
       public PolicyCommandBus(SpringRegistry registry) {
           super(registry);
       }
   }
   ```

### Option 2: Complete Replacement (AGGRESSIVE)

Replace the entire command-bus module with Spring-native implementation. This would affect all services using the command-bus.

**Risk**: High - Would require migrating all services simultaneously

---

## Implementation Steps

### Phase 1: Create Spring Command Bus Classes

1. Create `SpringRegistry.java` in command-bus module
2. Create `SpringCommandProvider.java` in command-bus module
3. Create `SpringQueryProvider.java` in command-bus module
4. Create `SpringCommandBus.java` in command-bus module

### Phase 2: Update policy-service

5. Modify `PolicyRegistry.java` to use Spring ApplicationContext
6. Modify `PolicyCommandBus.java` to extend SpringCommandBus
7. Update imports to remove Micronaut dependencies

### Phase 3: Build and Test

8. Build command-bus module: `mvn clean install -DskipTests`
9. Build policy-service: `mvn clean install -DskipTests`
10. Rebuild Docker image
11. Test service startup

### Phase 4: Verify Functionality

12. Test command execution
13. Test query execution
14. Verify handler registration
15. Check for memory leaks or performance issues

---

## Technical Details

### Spring Generic Type Resolution

Replace Micronaut's `GenericTypeUtils.resolveInterfaceTypeArguments()` with Spring's approach:

```java
import org.springframework.core.ResolvableType;

// Micronaut way
Class<?>[] generics = GenericTypeUtils.resolveInterfaceTypeArguments(handlerClass, CommandHandler.class);

// Spring way
ResolvableType resolvableType = ResolvableType.forClass(handlerClass).as(CommandHandler.class);
Class<?>[] generics = resolvableType.resolveGenerics();
```

### Spring Bean Discovery

Replace Micronaut's `getBeanDefinitions()` with Spring's approach:

```java
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;

// Or use ApplicationContext directly
Map<String, CommandHandler> handlers = applicationContext.getBeansOfType(CommandHandler.class);
```

### Spring Bean Retrieval

Both frameworks use similar syntax:

```java
// Micronaut
H bean = applicationContext.getBean(type);

// Spring
H bean = applicationContext.getBean(type);
```

---

## Dependencies Required

### command-bus/pom.xml

Add Spring dependencies (if not already present):

```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>5.3.31</version>
    <scope>provided</scope>
</dependency>
```

---

## Testing Strategy

### Unit Tests
- Test SpringRegistry bean discovery
- Test generic type resolution
- Test command/query handler registration
- Test command/query execution

### Integration Tests
- Test with actual Spring Boot application
- Verify all handlers are discovered
- Test command execution end-to-end
- Test query execution end-to-end

### Regression Tests
- Ensure existing Micronaut services still work (if maintaining backward compatibility)
- Verify no performance degradation

---

## Rollback Plan

If migration fails:
1. Revert policy-service changes
2. Keep using Micronaut-based command-bus
3. Document issues for future attempts

---

## Impact Assessment

### Services Affected
- **policy-service** - Direct impact, requires migration
- **Other services** - May use same command-bus pattern

### Risk Level
- **Medium-High**: Core infrastructure component
- **Complexity**: Moderate - mainly dependency injection changes
- **Testing Required**: Extensive

### Estimated Effort
- **Development**: 4-6 hours
- **Testing**: 2-3 hours
- **Documentation**: 1 hour
- **Total**: 7-10 hours

---

## Success Criteria

✅ policy-service starts without errors
✅ No Micronaut dependencies in runtime classpath
✅ Command handlers are discovered and registered
✅ Query handlers are discovered and registered
✅ Commands execute successfully
✅ Queries execute successfully
✅ No memory leaks
✅ Performance is acceptable

---

## Next Steps

1. **Decision Required**: Choose Option 1 (Recommended) or Option 2
2. **Resource Allocation**: Assign developer for implementation
3. **Timeline**: Schedule migration work
4. **Communication**: Notify team of upcoming changes

---

## Current Workaround

**None available** - The service cannot start without this migration.

---

## Related Documentation

- [SPRING_AOP_ANALYSIS_AND_FIX.md](SPRING_AOP_ANALYSIS_AND_FIX.md) - RestTemplate fix
- [POLICY_SERVICE_FIX_DEPLOYMENT_GUIDE.md](POLICY_SERVICE_FIX_DEPLOYMENT_GUIDE.md) - Deployment guide
- [MICRONAUT_TO_SPRING_AOP_MIGRATION_ANALYSIS.md](MICRONAUT_TO_SPRING_AOP_MIGRATION_ANALYSIS.md) - Overall migration analysis
