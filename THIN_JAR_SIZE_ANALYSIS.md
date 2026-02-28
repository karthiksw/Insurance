# Thin JAR Size Increase Analysis

## Problem Statement

After migrating from Micronaut to Spring Boot, the `micronaut-microservices-internal-thin-jar.jar` size increased dramatically:

- **Before (Micronaut)**: 1,365 KB (1.3 MB)
- **After (Spring Boot)**: 162,359 KB (158.5 MB)
- **Increase**: 119x larger (11,900% increase)

---

## Root Cause Analysis

### Issue: Thin JAR is NOT Thin Anymore

The thin JAR aggregator configuration is **unpacking ALL service implementation JARs**, which are Spring Boot fat JARs containing all their dependencies.

### Evidence:

**Total classes in thin JAR**: 24,788 classes

**Breakdown by package**:
| Package | Class Count | Purpose |
|---------|-------------|---------|
| `pl/altkom/asc/lab/micronaut/poc` | 326 | Your application code |
| `io/micronaut` | 3,984 | Micronaut framework (16%) |
| `org/springframework` | 68 | Spring annotations |
| `com/*` (various) | 2,302 | Third-party libraries |
| Other packages | ~18,108 | Other dependencies |

### Root Cause in Configuration:

**File**: `thin-jar-aggregator/pom.xml`

```xml
<dependencies>
    <!-- Service Implementations - PROBLEM! -->
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>product-service</artifactId>  <!-- Spring Boot FAT JAR -->
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>pricing-service</artifactId>  <!-- Spring Boot FAT JAR -->
        <version>1.0</version>
    </dependency>
    <!-- ... 8 more service fat JARs ... -->
</dependencies>
```

**File**: `thin-jar-aggregator/src/assembly/thin-jar.xml`

```xml
<dependencySets>
    <dependencySet>
        <outputDirectory>/</outputDirectory>
        <scope>compile</scope>
        <useTransitiveDependencies>false</useTransitiveDependencies>
        <unpack>true</unpack>  <!-- PROBLEM: Unpacks EVERYTHING! -->
    </dependencySet>
</dependencySets>
```

---

## Why This Happened

### Micronaut (Before):
1. **Micronaut services** were built as **thin JARs** (only application code)
2. Dependencies were external (not packaged in service JARs)
3. Thin JAR aggregator unpacked only application classes (~1.3 MB)

### Spring Boot (After):
1. **Spring Boot services** are built as **fat JARs** (application + all dependencies)
2. Each service JAR contains Spring Framework, Spring Boot, and all libraries
3. Thin JAR aggregator unpacks ALL 10 service fat JARs, including:
   - Spring Framework (~20 MB per service)
   - Spring Boot (~15 MB per service)
   - Micronaut framework (still present as transitive dependency)
   - Kafka, Elasticsearch, MongoDB drivers
   - Jackson, Logback, and other libraries

---

## Detailed Size Breakdown

### Service JAR Sizes (Spring Boot Fat JARs):
| Service | JAR Size |
|---------|----------|
| product-service | 55.3 MB |
| pricing-service | 69.9 MB |
| auth-service | 49.7 MB |
| policy-service | 83.6 MB |
| payment-service | 80.6 MB |
| chat-service | 50.1 MB |
| documents-service | 85.3 MB |
| policy-search-service | 82.3 MB |
| dashboard-service | 79.7 MB |
| agent-portal-gateway | 54.8 MB |
| **Total** | **691.3 MB** |

When the thin JAR aggregator unpacks all 10 services, it extracts ~691 MB of content, but due to deduplication of common libraries, the final size is 162 MB.

---

## Solution Options

### Option 1: Exclude Service Implementations (RECOMMENDED)

**Change**: Remove service implementation dependencies, keep only API modules

**Modified `thin-jar-aggregator/pom.xml`**:
```xml
<dependencies>
    <!-- Command Bus -->
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>command-bus-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>command-bus</artifactId>
        <version>1.0</version>
    </dependency>

    <!-- API Contracts ONLY - NO SERVICE IMPLEMENTATIONS -->
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>dashboard-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>documents-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>payment-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>policy-search-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>policy-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>pricing-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    <dependency>
        <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
        <artifactId>product-service-api</artifactId>
        <version>1.0</version>
    </dependency>
    
    <!-- REMOVE ALL SERVICE IMPLEMENTATIONS -->
    <!-- agent-portal-gateway, auth-service, chat-service, etc. -->
</dependencies>
```

**Expected Result**: Thin JAR size ~50-100 KB (API contracts only)

---

### Option 2: Use Maven Classifier for Thin JARs

**Change**: Configure Spring Boot plugin to create both fat and thin JARs

**Add to each service's `pom.xml`**:
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <executions>
                <!-- Fat JAR (default) -->
                <execution>
                    <id>repackage</id>
                    <goals>
                        <goal>repackage</goal>
                    </goals>
                </execution>
                <!-- Thin JAR (classifier) -->
                <execution>
                    <id>build-info</id>
                    <goals>
                        <goal>build-info</goal>
                    </goals>
                    <configuration>
                        <classifier>classes</classifier>
                        <excludeDevtools>true</excludeDevtools>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

Then reference thin JARs in aggregator:
```xml
<dependency>
    <groupId>pl.altkom.asc.lab.micronaut.poc</groupId>
    <artifactId>product-service</artifactId>
    <version>1.0</version>
    <classifier>classes</classifier>  <!-- Use thin JAR -->
</dependency>
```

**Expected Result**: Thin JAR size ~2-5 MB (application classes only)

---

### Option 3: Use Maven Dependency Plugin with Includes

**Change**: Use dependency plugin to extract only specific packages

**Modified `thin-jar-aggregator/src/assembly/thin-jar.xml`**:
```xml
<dependencySets>
    <dependencySet>
        <outputDirectory>/</outputDirectory>
        <scope>compile</scope>
        <useTransitiveDependencies>false</useTransitiveDependencies>
        <unpack>true</unpack>
        <includes>
            <!-- Only include application packages -->
            <include>pl/altkom/asc/lab/micronaut/poc/**</include>
        </includes>
        <excludes>
            <!-- Exclude all framework packages -->
            <exclude>org/springframework/**</exclude>
            <exclude>io/micronaut/**</exclude>
            <exclude>com/fasterxml/**</exclude>
            <exclude>org/apache/**</exclude>
            <!-- Add more excludes as needed -->
        </excludes>
    </dependencySet>
</dependencySets>
```

**Expected Result**: Thin JAR size ~1-3 MB (application classes only)

---

## Recommended Solution

**Option 1** is the cleanest and most maintainable:

1. **Remove all service implementation dependencies** from `thin-jar-aggregator/pom.xml`
2. **Keep only API contract modules** (8 modules + command-bus)
3. **Rebuild**: `mvn clean package -P agentic-ai-thin-jar -DskipTests`

### Benefits:
- ✅ Thin JAR contains only API contracts (~50-100 KB)
- ✅ No framework dependencies
- ✅ Fast build times
- ✅ True "thin" JAR for shared APIs
- ✅ Service implementations remain as separate fat JARs

### Implementation Steps:

```bash
# 1. Edit thin-jar-aggregator/pom.xml
# Remove lines 72-122 (all service implementation dependencies)

# 2. Rebuild thin JAR
cd thin-jar-aggregator
mvn clean package -P agentic-ai-thin-jar -DskipTests

# 3. Verify size
dir target\*.jar
# Expected: micronaut-microservices-internal-thin-jar.jar ~50-100 KB
```

---

## Comparison Table

| Aspect | Before (Micronaut) | After (Spring Boot - Current) | After (Spring Boot - Fixed) |
|--------|-------------------|-------------------------------|----------------------------|
| Thin JAR Size | 1.3 MB | 162 MB | ~0.1 MB |
| Total Classes | ~1,200 | 24,788 | ~350 |
| Application Classes | ~300 | 326 | ~350 |
| Framework Classes | ~900 (Micronaut) | 24,462 (Spring + Micronaut) | 0 |
| Purpose | API contracts + some impl | Everything (fat JARs unpacked) | API contracts only |
| Build Time | Fast | Slow (unpacks 10 fat JARs) | Fast |

---

## Conclusion

The 119x size increase is caused by the thin JAR aggregator **unpacking all 10 Spring Boot fat JARs** instead of just API contracts. 

**Root Cause**: Configuration includes service implementations (fat JARs) instead of just API modules (thin JARs).

**Solution**: Remove service implementation dependencies from `thin-jar-aggregator/pom.xml`, keeping only the 8 API modules + command-bus.

**Expected Result**: Thin JAR size will return to ~50-100 KB (similar to original 1.3 MB Micronaut version).

---

**Analysis Date**: January 27, 2026  
**Issue**: Thin JAR bloat after Spring Boot migration  
**Status**: Root cause identified, solution provided