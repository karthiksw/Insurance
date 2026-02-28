package pl.altkom.asc.lab.micronaut.poc.documents.domain

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent

@Component
class PolicyRegisteredListener(private val policyDocumentRepository: PolicyDocumentRepository,
                               private val reportGenerator: ReportGenerator) {

    @KafkaListener(topics = ["policy-registered"], groupId = "policy-registered-listener")
    fun onPolicyRegistered(event: PolicyRegisteredEvent) {
        val generatedDocument = reportGenerator.generate(event)

        if (generatedDocument != null) {
            val policyDocument = PolicyDocument(
                    id = null,
                    policyNumber = event.policy.number,
                    bytes = generatedDocument
            )

            policyDocumentRepository.add(policyDocument)
        }
    }
}
