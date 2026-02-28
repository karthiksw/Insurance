package pl.altkom.asc.lab.micronaut.poc.command.bus;

import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Command;
import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Query;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unchecked")
public class Registry {

    private Map<Class<? extends Command>, CommandProvider> commandProviderMap = new HashMap<>();
    private Map<Class<? extends Query>, QueryProvider> queryProviderMap = new HashMap<>();

    public Registry(ApplicationContext applicationContext) {
        Map<String, CommandHandler> commandHandlers = applicationContext.getBeansOfType(CommandHandler.class);
        commandHandlers.forEach((name, handler) -> registerCommand(applicationContext, handler));

        Map<String, QueryHandler> queryHandlers = applicationContext.getBeansOfType(QueryHandler.class);
        queryHandlers.forEach((name, handler) -> registerQuery(applicationContext, handler));
    }

    private void registerCommand(ApplicationContext applicationContext, CommandHandler handler) {
        Class<CommandHandler> handlerClass = (Class<CommandHandler>) handler.getClass();
        ResolvableType resolvableType = ResolvableType.forClass(handlerClass).as(CommandHandler.class);
        Class<?>[] generics = resolvableType.resolveGenerics();
        Class<? extends Command> commandType = (Class<? extends Command>) generics[1];
        commandProviderMap.put(commandType, new CommandProvider(applicationContext, handlerClass));
    }

    private void registerQuery(ApplicationContext applicationContext, QueryHandler handler) {
        Class<QueryHandler> handlerClass = (Class<QueryHandler>) handler.getClass();
        ResolvableType resolvableType = ResolvableType.forClass(handlerClass).as(QueryHandler.class);
        Class<?>[] generics = resolvableType.resolveGenerics();
        Class<? extends Query> queryType = (Class<? extends Query>) generics[1];
        queryProviderMap.put(queryType, new QueryProvider(applicationContext, handlerClass));
    }

    <R, C extends Command<R>> CommandHandler<R, C> getCmd(Class<C> commandClass) {
        return commandProviderMap.get(commandClass).get();
    }

    <R, C extends Query<R>> QueryHandler<R, C> getQuery(Class<C> commandClass) {
        return queryProviderMap.get(commandClass).get();
    }
}
