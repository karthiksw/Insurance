package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import javax.validation.constraints.NotNull;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferResult;

public interface OfferOperations {
    @PostMapping("/")
    CreateOfferResult create(@RequestBody @NotNull CreateOfferCommand cmd);
}
