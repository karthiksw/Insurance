package pl.altkom.asc.lab.micronaut.poc.pricing.intrastructure.adapters.web;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.validation.annotation.Validated;
import pl.altkom.asc.lab.micronaut.poc.pricing.commands.CalculatePriceHandler;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.PricingOperations;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceCommand;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceResult;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/pricing")
@Validated
public class PricingController implements PricingOperations {

    private final CalculatePriceHandler calculatePriceHandler;

    public PricingController(CalculatePriceHandler calculatePriceHandler) {
        this.calculatePriceHandler = calculatePriceHandler;
    }

    @Override
    @PostMapping("/calculate")
    public CalculatePriceResult calculatePrice(@RequestBody @NotNull CalculatePriceCommand cmd) {
        return calculatePriceHandler.handle(cmd);
    }
}
