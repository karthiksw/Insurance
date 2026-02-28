package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.PolicyOperations;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getpolicydetails.GetPolicyDetailsQueryResult;

@Component
public class PolicyGatewayClient implements PolicyOperations {

    private final RestTemplate restTemplate;
    private final String policyServiceUrl;

    public PolicyGatewayClient(RestTemplate restTemplate,
                              @Value("${POLICY_SERVICE_URL:http://localhost:8084}") String policyServiceUrl) {
        this.restTemplate = restTemplate;
        this.policyServiceUrl = policyServiceUrl;
    }

    public CreateOfferResult createOffer(CreateOfferCommand cmd) {
        try {
            return restTemplate.postForObject(policyServiceUrl + "/offers", cmd, CreateOfferResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public GetPolicyDetailsQueryResult get(String policyNumber) {
        try {
            return restTemplate.getForObject(policyServiceUrl + "/policies/" + policyNumber, GetPolicyDetailsQueryResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public CreatePolicyResult create(CreatePolicyCommand cmd) {
        try {
            return restTemplate.postForObject(policyServiceUrl + "/policies", cmd, CreatePolicyResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public TerminatePolicyResult terminate(TerminatePolicyCommand cmd) {
        try {
            return restTemplate.postForObject(policyServiceUrl + "/policies/terminate", cmd, TerminatePolicyResult.class);
        } catch (Exception e) {
            return null;
        }
    }
}
