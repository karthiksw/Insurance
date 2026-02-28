package pl.altkom.asc.lab.micronaut.poc.policy.search.readmodel;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyTerminatedEvent;

@Component
public class PolicyTerminatedListener extends AbstractPolicyListener {

    @KafkaListener(topics = "policy-terminated", groupId = "policy-terminated-listener")
    public void onPolicyTerminated(PolicyTerminatedEvent event) {
        saveMappedPolicy(event.getPolicy());
    }
}
