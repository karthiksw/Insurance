package pl.altkom.asc.lab.micronaut.poc.dashboard.infrastructure.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.altkom.asc.lab.micronaut.poc.command.bus.CommandBus;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringCommandBus;
import pl.altkom.asc.lab.micronaut.poc.command.bus.SpringRegistry;

@Configuration
public class CommandBusConfig {

    @Bean
    public SpringRegistry springRegistry(ApplicationContext applicationContext) {
        return new SpringRegistry(applicationContext);
    }

    @Bean
    public CommandBus commandBus(SpringRegistry registry) {
        return new SpringCommandBus(registry);
    }
}

// Made with Bob
