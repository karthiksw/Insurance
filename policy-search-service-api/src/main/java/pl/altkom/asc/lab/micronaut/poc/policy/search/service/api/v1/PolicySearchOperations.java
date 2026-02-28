package pl.altkom.asc.lab.micronaut.poc.policy.search.service.api.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import io.reactivex.Maybe;
import pl.altkom.asc.lab.micronaut.poc.policy.search.service.api.v1.queries.findpolicy.FindPolicyQueryResult;

public interface PolicySearchOperations {

    @GetMapping
    Maybe<FindPolicyQueryResult> policies(@RequestParam("q") String queryText);
}
