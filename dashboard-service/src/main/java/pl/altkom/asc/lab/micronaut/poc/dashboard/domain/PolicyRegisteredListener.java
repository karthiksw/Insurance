package pl.altkom.asc.lab.micronaut.poc.dashboard.domain;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent;

@Component
public class PolicyRegisteredListener {

    private final PolicyRepository policyRepository;

    public PolicyRegisteredListener(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @KafkaListener(topics = "policy-registered", groupId = "policy-registered-dashboard-listener")
    public void onPolicyRegistered(PolicyRegisteredEvent event) {
        policyRepository.save(new PolicyDocument(
                event.getPolicy().getNumber(),
                event.getPolicy().getFrom(),
                event.getPolicy().getTo(),
                event.getPolicy().getPolicyHolder(),
                event.getPolicy().getProductCode(),
                event.getPolicy().getTotalPremium(),
                event.getPolicy().getAgentLogin()
        ));
    }
}
