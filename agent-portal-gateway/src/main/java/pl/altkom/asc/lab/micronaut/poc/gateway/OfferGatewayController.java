package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.PolicyGatewayClient;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferCommand;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.createoffer.CreateOfferResult;

@RestController
@RequestMapping("/api/offers")
public class OfferGatewayController {

    private final PolicyGatewayClient client;

    public OfferGatewayController(PolicyGatewayClient client) {
        this.client = client;
    }

    @PostMapping(value = "/", consumes = "application/json")
    public CreateOfferResult create(@RequestBody CreateOfferCommand cmd) {
        return client.createOffer(cmd);
    }
}
