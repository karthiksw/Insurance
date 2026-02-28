package pl.altkom.asc.lab.micronaut.poc.documents.infrastructure.adapters.jsreport

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpEntity
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import pl.altkom.asc.lab.micronaut.poc.documents.domain.ReportGenerator
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRegisteredEvent
import java.net.URL

@Component
class JsReportGenerator(private val restTemplate: RestTemplate) : ReportGenerator {

    private val uri: String = "/api/report"

    @Value("\${jsreport.host}")
    private lateinit var host: String

    @Value("\${jsreport.port}")
    private lateinit var port: String

    override fun generate(event: PolicyRegisteredEvent): ByteArray? {
        val reportRequest = ReportRequest(
                Template("POLICY"),
                TemplateOptions(),
                event.policy
        )

        val headers = HttpHeaders()
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json")
        val httpEntity = HttpEntity(reportRequest, headers)
        
        val url = "http://$host:$port$uri"
        val response = restTemplate.postForEntity(url, httpEntity, ByteArray::class.java)
        return response?.body
    }
}