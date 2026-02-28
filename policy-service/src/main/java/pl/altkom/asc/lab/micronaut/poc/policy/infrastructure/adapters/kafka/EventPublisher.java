package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyTerminatedEvent;

@Component
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void policyRegisteredEvent(String policyNumber, PolicyRegisteredEvent event) {
        log.info("Publishing PolicyRegisteredEvent for policy: {}", policyNumber);
        kafkaTemplate.send("policy-registered", policyNumber, event);
        log.info("PolicyRegisteredEvent published successfully for policy: {}", policyNumber);
    }

    public void policyTerminatedEvent(String policyNumber, PolicyTerminatedEvent event) {
        kafkaTemplate.send("policy-terminated", policyNumber, event);
    }
}
