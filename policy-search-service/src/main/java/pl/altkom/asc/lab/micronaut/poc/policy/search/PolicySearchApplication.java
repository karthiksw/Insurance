package pl.altkom.asc.lab.micronaut.poc.policy.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableDiscoveryClient
@EnableKafka
@EnableConfigurationProperties
public class PolicySearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolicySearchApplication.class, args);
    }
}