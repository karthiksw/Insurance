package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.ProductGatewayClient;
import pl.altkom.asc.lab.micronaut.poc.product.service.api.v1.ProductDto;

@RestController
public class ProductGatewayController {

    private final ProductGatewayClient client;

    public ProductGatewayController(ProductGatewayClient client) {
        this.client = client;
    }

    @GetMapping("/api/products")
    public java.util.List<ProductDto> getAll() {
        return new java.util.ArrayList<>();
    }

    @GetMapping("/api/products/{productCode}")
    public ProductDto get(@PathVariable String productCode) {
        return client.get(productCode);
    }
}
