package pl.altkom.asc.lab.micronaut.poc.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Agent Portal Gateway entry point.
 *
 * Security is explicitly disabled here to allow all requests to pass through
 * without authentication/authorization. This is intentional for this project.
 */
@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
@EnableDiscoveryClient
public class AgentPortalGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgentPortalGatewayApplication.class, args);
    }
}