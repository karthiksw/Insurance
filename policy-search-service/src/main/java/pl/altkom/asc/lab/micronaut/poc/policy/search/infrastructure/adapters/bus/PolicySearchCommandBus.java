package pl.altkom.asc.lab.micronaut.poc.policy.search.infrastructure.adapters.bus;

import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringCommandBus;

@Component
public class PolicySearchCommandBus extends SpringCommandBus {
    public PolicySearchCommandBus(PolicySearchRegistry registry) {
        super(registry);
    }
}

// Made with Bob
