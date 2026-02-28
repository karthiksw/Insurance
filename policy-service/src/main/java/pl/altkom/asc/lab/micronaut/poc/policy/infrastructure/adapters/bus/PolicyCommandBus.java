package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.bus;

import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringCommandBus;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringRegistry;

@Component
public class PolicyCommandBus extends SpringCommandBus {
    public PolicyCommandBus(SpringRegistry registry) {
        super(registry);
    }
}
