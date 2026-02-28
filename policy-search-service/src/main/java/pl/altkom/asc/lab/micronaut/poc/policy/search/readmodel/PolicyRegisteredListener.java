package pl.altkom.asc.lab.micronaut.poc.policy.search.readmodel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent;

@Component
public class PolicyRegisteredListener extends AbstractPolicyListener {

    private static final Logger log = LoggerFactory.getLogger(PolicyRegisteredListener.class);

    @KafkaListener(topics = "policy-registered", groupId = "policy-registered-listener")
    public void onPolicyRegistered(PolicyRegisteredEvent event) {
        log.info("Received PolicyRegisteredEvent for policy: {}", event.getPolicy().getNumber());
        saveMappedPolicy(event.getPolicy());
        log.info("Policy saved to Elasticsearch: {}", event.getPolicy().getNumber());
    }
}
