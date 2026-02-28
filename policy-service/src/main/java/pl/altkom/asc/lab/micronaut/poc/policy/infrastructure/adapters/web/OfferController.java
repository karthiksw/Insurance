package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.web;

import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import pl.altkom.asc.lab.micronaut.poc.command.bus.CommandBus;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.OfferOperations;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferResult;

@Validated
@RestController
@RequestMapping("/offers")
public class OfferController implements OfferOperations {

    private final CommandBus bus;

    public OfferController(CommandBus bus) {
        this.bus = bus;
    }

    @Override
    @PostMapping
    public CreateOfferResult create(@RequestBody CreateOfferCommand cmd) {
        return bus.executeCommand(cmd);
    }
}
