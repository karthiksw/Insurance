package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.restclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceCommand;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.commands.calculateprice.CalculatePriceResult;
import pl.altkom.asc.lab.micronaut.poc.pricing.service.api.v1.PricingOperations;

@Component
public class PricingClient implements PricingOperations {

    private final RestTemplate restTemplate;
    private final String pricingServiceUrl;

    public PricingClient(RestTemplate restTemplate, @Value("${pricing-service.url:http://localhost:8080}") String pricingServiceUrl) {
        this.restTemplate = restTemplate;
        this.pricingServiceUrl = pricingServiceUrl;
    }

    @Override
    public CalculatePriceResult calculatePrice(CalculatePriceCommand cmd) {
        return restTemplate.postForObject(
            pricingServiceUrl + "/pricing/calculate",
            cmd,
            CalculatePriceResult.class
        );
    }
}