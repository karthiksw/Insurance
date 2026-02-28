package pl.altkom.asc.lab.micronaut.poc.policy.search.infrastructure.adapters.bus;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringRegistry;

@Component
public class PolicySearchRegistry extends SpringRegistry {
    public PolicySearchRegistry(ApplicationContext applicationContext) {
        super(applicationContext);
    }
}

// Made with Bob
