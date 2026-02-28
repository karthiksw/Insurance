package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.PolicyGatewayClient;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.PolicySearchGatewayClient;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getpolicydetails.GetPolicyDetailsQueryResult;

@RestController
@RequestMapping("/api/policies")
public class PolicyGatewayController {

    private final PolicyGatewayClient policyClient;
    private final PolicySearchGatewayClient policySearchClient;

    public PolicyGatewayController(PolicyGatewayClient policyClient, PolicySearchGatewayClient policySearchClient) {
        this.policyClient = policyClient;
        this.policySearchClient = policySearchClient;
    }

    @GetMapping
    public Object policies(@RequestParam(value = "q", defaultValue = "*") String q) {
        return policySearchClient.policies(q);
    }

    @GetMapping("/{policyNumber}")
    public GetPolicyDetailsQueryResult get(@PathVariable String policyNumber) {
        return policyClient.get(policyNumber);
    }

    @PostMapping("/create")
    public CreatePolicyResult create(@RequestBody CreatePolicyCommand cmd) {
        // Agent login will be extracted from JWT token by the backend policy-service
        return policyClient.create(cmd);
    }

    @PostMapping("/terminate")
    public TerminatePolicyResult terminate(@RequestBody TerminatePolicyCommand cmd) {
        return policyClient.terminate(cmd);
    }
}
