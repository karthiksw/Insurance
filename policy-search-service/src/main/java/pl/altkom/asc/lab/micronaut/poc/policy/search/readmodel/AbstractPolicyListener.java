package pl.altkom.asc.lab.micronaut.poc.policy.search.readmodel;

import org.springframework.beans.factory.annotation.Autowired;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.dto.PolicyDto;

abstract class AbstractPolicyListener {

    @Autowired
    private PolicyViewRepository policyViewRepository;

    void saveMappedPolicy(PolicyDto policy) {
        PolicyView view = PolicyViewAssembler.map(policy);
        policyViewRepository.save(view);
    }
}
