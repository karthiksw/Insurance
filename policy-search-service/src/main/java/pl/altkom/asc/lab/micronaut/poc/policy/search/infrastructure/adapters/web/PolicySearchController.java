package pl.altkom.asc.lab.micronaut.poc.policy.search.infrastructure.adapters.web;

import io.reactivex.Maybe;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.command.bus.CommandBus;
import pl.altkom.asc.lab.micronaut.poc.policy.search.service.api.v1.PolicySearchOperations;
import pl.altkom.asc.lab.micronaut.poc.policy.search.service.api.v1.queries.findpolicy.FindPolicyQuery;
import pl.altkom.asc.lab.micronaut.poc.policy.search.service.api.v1.queries.findpolicy.FindPolicyQueryResult;

@RestController
@RequestMapping("/policies")
public class PolicySearchController implements PolicySearchOperations {

    private final CommandBus bus;

    public PolicySearchController(CommandBus bus) {
        this.bus = bus;
    }

    @Override
    @GetMapping
    public Maybe<FindPolicyQueryResult> policies(@RequestParam("q") String queryText) {
        return bus.executeQuery(new FindPolicyQuery(queryText));
    }
}
