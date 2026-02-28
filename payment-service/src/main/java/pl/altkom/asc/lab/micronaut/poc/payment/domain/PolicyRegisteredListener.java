package pl.altkom.asc.lab.micronaut.poc.payment.domain;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.dto.PolicyDto;

import java.util.Optional;

@Component
public class PolicyRegisteredListener {

    private final PolicyAccountRepository policyAccountRepository;
    private final PolicyAccountNumberGenerator policyAccountNumberGenerator;

    public PolicyRegisteredListener(PolicyAccountRepository policyAccountRepository,
                                    PolicyAccountNumberGenerator policyAccountNumberGenerator) {
        this.policyAccountRepository = policyAccountRepository;
        this.policyAccountNumberGenerator = policyAccountNumberGenerator;
    }

    @KafkaListener(topics = "policy-registered")
    void onPolicyRegistered(PolicyRegisteredEvent event) {
        Optional<PolicyAccount> accountOpt = policyAccountRepository.findByPolicyNumber(event.getPolicy().getNumber());

        if (!accountOpt.isPresent())
            createAccount(event.getPolicy());
    }

    private void createAccount(PolicyDto policy) {
        policyAccountRepository.save(new PolicyAccount(policy.getNumber(), policyAccountNumberGenerator.generate()));
    }

}
