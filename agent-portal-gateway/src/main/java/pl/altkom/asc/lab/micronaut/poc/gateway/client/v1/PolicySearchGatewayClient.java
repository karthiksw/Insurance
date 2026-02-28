package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PolicySearchGatewayClient {
    
    private final RestTemplate restTemplate;
    private final String policySearchServiceUrl;

    public PolicySearchGatewayClient(RestTemplate restTemplate,
                                    @Value("${POLICY_SEARCH_SERVICE_URL:http://localhost:8088}") String policySearchServiceUrl) {
        this.restTemplate = restTemplate;
        this.policySearchServiceUrl = policySearchServiceUrl;
    }

    public Object policies(String query) {
        try {
            return restTemplate.getForObject(policySearchServiceUrl + "/policies?q=" + query, Object.class);
        } catch (Exception e) {
            return null;
        }
    }
}
