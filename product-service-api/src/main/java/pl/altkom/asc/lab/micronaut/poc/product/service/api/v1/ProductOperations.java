package pl.altkom.asc.lab.micronaut.poc.product.service.api.v1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.reactivex.Maybe;
import io.reactivex.Single;

import java.util.List;

public interface ProductOperations {

    @GetMapping
    Single<List<ProductDto>> getAll();

    @GetMapping("/{productCode}")
    Maybe<ProductDto> get(@PathVariable String productCode);
}
