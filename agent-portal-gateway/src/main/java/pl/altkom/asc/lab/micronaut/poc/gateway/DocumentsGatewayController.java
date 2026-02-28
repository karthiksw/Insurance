package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.altkom.asc.lab.micronaut.poc.documents.api.queries.finddocuments.FindDocumentsResult;
import pl.altkom.asc.lab.micronaut.poc.gateway.client.v1.DocumentsGatewayClient;

@RestController
@RequestMapping("/api/documents")
public class DocumentsGatewayController {

    private final DocumentsGatewayClient client;

    public DocumentsGatewayController(DocumentsGatewayClient client) {
        this.client = client;
    }

    @GetMapping("/{policyNumber}")
    public FindDocumentsResult find(@PathVariable String policyNumber) {
        return client.find(policyNumber);
    }
}

