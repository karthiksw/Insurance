package pl.altkom.asc.lab.micronaut.poc.documents.infrastructure.annotations;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PACKAGE, ElementType.TYPE})
@ConditionalOnProperty(name = "datasources.default.url")
@Profile("!test")
public @interface RequiresJdbc {
}
