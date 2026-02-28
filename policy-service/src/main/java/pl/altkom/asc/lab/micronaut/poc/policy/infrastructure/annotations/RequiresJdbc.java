package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.annotations;

import org.springframework.context.annotation.Conditional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import javax.sql.DataSource;
import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PACKAGE, ElementType.TYPE})
@ConditionalOnProperty(name = "spring.datasource.url")
public @interface RequiresJdbc {
}
