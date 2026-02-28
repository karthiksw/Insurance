package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.PaymentGatewayClient;

@RestController
@RequestMapping("/api/payments")
public class PaymentGatewayController {

    private final PaymentGatewayClient paymentClient;

    public PaymentGatewayController(PaymentGatewayClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    @GetMapping("/accounts")
    public Object accounts() {
        return paymentClient.accounts();
    }
}
