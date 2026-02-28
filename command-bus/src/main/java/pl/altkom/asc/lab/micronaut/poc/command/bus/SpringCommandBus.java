package pl.altkom.asc.lab.micronaut.poc.command.bus;

import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Command;
import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Query;

/**
 * Spring-compatible command bus implementation.
 * This replaces the Micronaut-specific MicronautCommandBus class.
 * 
 * Provides a unified interface for executing commands and queries,
 * delegating to the appropriate handlers registered in SpringRegistry.
 */
public class SpringCommandBus implements CommandBus {

    private final SpringRegistry registry;

    public SpringCommandBus(SpringRegistry registry) {
        this.registry = registry;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> R executeCommand(C command) {
        CommandHandler<R, C> commandHandler = (CommandHandler<R, C>) registry.getCmd(command.getClass());
        return commandHandler.handle(command);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, Q extends Query<R>> R executeQuery(Q query) {
        QueryHandler<R, Q> queryHandler = (QueryHandler<R, Q>) registry.getQuery(query.getClass());
        return queryHandler.handle(query);
    }
}

// Made with Bob
