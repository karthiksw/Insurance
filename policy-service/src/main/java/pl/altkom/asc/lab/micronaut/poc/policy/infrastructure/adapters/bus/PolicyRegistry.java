package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.bus;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringRegistry;

@Component
public class PolicyRegistry extends SpringRegistry {
    public PolicyRegistry(ApplicationContext applicationContext) {
        super(applicationContext);
    }
}
