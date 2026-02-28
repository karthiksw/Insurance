package pl.altkom.asc.lab.micronaut.poc.documents

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

@SpringBootApplication
@EnableDiscoveryClient
open class DocumentsApplication

fun main(args: Array<String>) {
    SpringApplication.run(DocumentsApplication::class.java, *args)
}

// Made with Bob
