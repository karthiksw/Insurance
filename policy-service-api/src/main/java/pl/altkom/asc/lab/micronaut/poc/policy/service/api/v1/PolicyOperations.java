package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getpolicydetails.GetPolicyDetailsQueryResult;

import javax.validation.constraints.NotNull;

public interface PolicyOperations {

    @GetMapping("/{policyNumber}")
    GetPolicyDetailsQueryResult get(@PathVariable @NotNull String policyNumber);

    @PostMapping
    CreatePolicyResult create(@RequestBody @NotNull CreatePolicyCommand cmd);

    @PostMapping("/terminate")
    TerminatePolicyResult terminate(@RequestBody @NotNull TerminatePolicyCommand cmd);
}
