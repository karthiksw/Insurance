package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.product.service.api.v1.ProductDto;

@Component
public class ProductGatewayClient {

    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductGatewayClient(RestTemplate restTemplate,
                               @Value("${PRODUCT_SERVICE_URL:http://localhost:8080}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    public ProductDto get(String productCode) {
        try {
            return restTemplate.getForObject(productServiceUrl + "/products/" + productCode, ProductDto.class);
        } catch (Exception e) {
            return null;
        }
    }
}

@Configuration
class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
