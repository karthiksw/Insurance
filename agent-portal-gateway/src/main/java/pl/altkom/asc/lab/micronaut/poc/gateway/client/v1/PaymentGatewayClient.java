package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PaymentGatewayClient {

    private final RestTemplate restTemplate;

    public PaymentGatewayClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Object accounts() {
        try {
            return restTemplate.getForObject("http://payment-service/payment/accounts", Object.class);
        } catch (Exception e) {
            return null;
        }
    }

    public Object accountBalance(String policyNumber) {
        try {
            return restTemplate.getForObject("http://payment-service/payment/accounts/" + policyNumber + "/balance", Object.class);
        } catch (Exception e) {
            return null;
        }
    }
}
