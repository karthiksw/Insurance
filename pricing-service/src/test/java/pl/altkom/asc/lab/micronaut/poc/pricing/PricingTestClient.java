package pl.altkom.asc.lab.micronaut.poc.pricing;

import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceCommand;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceResult;

import javax.validation.constraints.NotNull;

/**
 * Spring Boot test client for pricing service
 */
public class PricingTestClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PricingTestClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl + "/pricing";
    }

    public CalculatePriceResult calculatePrice(@NotNull CalculatePriceCommand cmd) {
        return restTemplate.postForObject(
            baseUrl + "/calculate",
            cmd,
            CalculatePriceResult.class
        );
    }
}

