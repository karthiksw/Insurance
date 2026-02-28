package pl.altkom.asc.lab.micronaut.poc.payment.infrastructure.adapters.mock;

import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.payment.domain.PolicyAccountNumberGenerator;

import java.util.UUID;

@Component
public class MockPolicyAccountNumberGenerator implements PolicyAccountNumberGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
