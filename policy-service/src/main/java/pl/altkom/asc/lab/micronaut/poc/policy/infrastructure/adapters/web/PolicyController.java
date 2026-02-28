package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.web;

import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import pl.altkom.asc.lab.micronaut.poc.command.bus.CommandBus;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.PolicyOperations;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createpolicy.CreatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.terminatepolicy.TerminatePolicyResult;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getpolicydetails.GetPolicyDetailsQuery;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getpolicydetails.GetPolicyDetailsQueryResult;

@Validated
@RestController
@RequestMapping("/policies")
public class PolicyController implements PolicyOperations {

    private final CommandBus bus;

    public PolicyController(CommandBus bus) {
        this.bus = bus;
    }

    @Override
    @GetMapping("/{policyNumber}")
    public GetPolicyDetailsQueryResult get(@PathVariable("policyNumber") String policyNumber) {
        return bus.executeQuery(new GetPolicyDetailsQuery(policyNumber));
    }

    @Override
    @PostMapping
    public CreatePolicyResult create(@RequestBody CreatePolicyCommand cmd) {
        return bus.executeCommand(cmd);
    }

    @Override
    @PostMapping("/terminate")
    public TerminatePolicyResult terminate(@RequestBody TerminatePolicyCommand cmd) {
        return bus.executeCommand(cmd);
    }
}

