package pl.altkom.asc.lab.micronaut.poc.command.bus;

import org.springframework.context.ApplicationContext;

/**
 * Spring-compatible command provider for retrieving command handlers from Spring context.
 * This replaces the Micronaut-specific CommandProvider.
 */
class SpringCommandProvider<H extends CommandHandler<?, ?>> {

    private final ApplicationContext applicationContext;
    private final Class<H> type;

    SpringCommandProvider(ApplicationContext applicationContext, Class<H> type) {
        this.applicationContext = applicationContext;
        this.type = type;
    }

    H get() {
        return applicationContext.getBean(type);
    }
}

// Made with Bob
