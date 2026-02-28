package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.web;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.Health;

@RestController
@RequestMapping("/hello")
public class HelloController {

    @GetMapping
    public HttpStatus index() {
        return HttpStatus.OK;
    }

    @GetMapping("/version")
    public Health version() {
        return new Health("1.0", "OK");
    }
}