package pl.altkom.asc.lab.micronaut.poc.command.bus;

import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Command;
import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Query;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring-compatible registry for command and query handlers.
 * This replaces the Micronaut-specific Registry class.
 * 
 * Discovers and registers all CommandHandler and QueryHandler beans from Spring context,
 * resolving their generic type parameters to map commands/queries to their handlers.
 */
@SuppressWarnings("unchecked")
public class SpringRegistry {

    private Map<Class<? extends Command>, SpringCommandProvider> commandProviderMap = new HashMap<>();
    private Map<Class<? extends Query>, SpringQueryProvider> queryProviderMap = new HashMap<>();

    public SpringRegistry(ApplicationContext applicationContext) {
        // Discover all CommandHandler beans
        Map<String, CommandHandler> commandHandlers = applicationContext.getBeansOfType(CommandHandler.class);
        commandHandlers.values().forEach(handler -> registerCommand(applicationContext, handler));

        // Discover all QueryHandler beans
        Map<String, QueryHandler> queryHandlers = applicationContext.getBeansOfType(QueryHandler.class);
        queryHandlers.values().forEach(handler -> registerQuery(applicationContext, handler));
    }

    private void registerCommand(ApplicationContext applicationContext, CommandHandler<?, ?> handler) {
        Class<? extends CommandHandler> handlerClass = handler.getClass();
        
        // Resolve generic type parameters using Spring's ResolvableType
        ResolvableType resolvableType = ResolvableType.forClass(handlerClass).as(CommandHandler.class);
        Class<?>[] generics = resolvableType.resolveGenerics();
        
        if (generics.length >= 2 && generics[1] != null) {
            Class<? extends Command> commandType = (Class<? extends Command>) generics[1];
            commandProviderMap.put(commandType, new SpringCommandProvider(applicationContext, handlerClass));
        }
    }

    private void registerQuery(ApplicationContext applicationContext, QueryHandler<?, ?> handler) {
        Class<? extends QueryHandler> handlerClass = handler.getClass();
        
        // Resolve generic type parameters using Spring's ResolvableType
        ResolvableType resolvableType = ResolvableType.forClass(handlerClass).as(QueryHandler.class);
        Class<?>[] generics = resolvableType.resolveGenerics();
        
        if (generics.length >= 2 && generics[1] != null) {
            Class<? extends Query> queryType = (Class<? extends Query>) generics[1];
            queryProviderMap.put(queryType, new SpringQueryProvider(applicationContext, handlerClass));
        }
    }

    <R, C extends Command<R>> CommandHandler<R, C> getCmd(Class<C> commandClass) {
        SpringCommandProvider provider = commandProviderMap.get(commandClass);
        if (provider == null) {
            throw new IllegalArgumentException("No handler registered for command: " + commandClass.getName());
        }
        return provider.get();
    }

    <R, C extends Query<R>> QueryHandler<R, C> getQuery(Class<C> queryClass) {
        SpringQueryProvider provider = queryProviderMap.get(queryClass);
        if (provider == null) {
            throw new IllegalArgumentException("No handler registered for query: " + queryClass.getName());
        }
        return provider.get();
    }
}

// Made with Bob
