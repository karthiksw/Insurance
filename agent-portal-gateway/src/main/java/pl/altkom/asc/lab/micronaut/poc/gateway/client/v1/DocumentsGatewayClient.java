package pl.altkom.asc.lab.micronaut.poc.gateway.client.v1;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.altkom.asc.lab.micronaut.poc.documents.api.DocumentsOperations;
import pl.altkom.asc.lab.micronaut.poc.documents.api.queries.finddocuments.FindDocumentsResult;

@Component
public class DocumentsGatewayClient implements DocumentsOperations {

    private final RestTemplate restTemplate;

    public DocumentsGatewayClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public FindDocumentsResult find(String policyNumber) {
        try {
            return restTemplate.getForObject("http://documents-service/documents/" + policyNumber, FindDocumentsResult.class);
        } catch (Exception e) {
            return null;
        }
    }
}
