package pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceCommand;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceResult;

import javax.validation.constraints.NotNull;

public interface PricingOperations {

    @PostMapping("/calculate")
    CalculatePriceResult calculatePrice(@RequestBody @NotNull CalculatePriceCommand cmd);
}
