package pl.altkom.asc.lab.micronaut.poc.product.service.infrastructure.adapters.web;

import io.reactivex.Maybe;
import io.reactivex.Single;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pl.altkom.asc.lab.micronaut.poc.product.service.api.v1.ProductDto;
import pl.altkom.asc.lab.micronaut.poc.product.service.api.v1.ProductOperations;
import pl.altkom.asc.lab.micronaut.poc.product.service.domain.Products;
import pl.altkom.asc.lab.micronaut.poc.product.service.infrastructure.adapters.web.ProductsAssembler;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductsController implements ProductOperations {

    private final Products products;

    public ProductsController(Products products) {
        this.products = products;
    }

    @Override
    @GetMapping
    public Single<List<ProductDto>> getAll() {
        return products.findAll().map(ProductsAssembler::map);
    }

    @Override
    @GetMapping("/{productCode}")
    public Maybe<ProductDto> get(@PathVariable String productCode) {
        return products.findOne(productCode).map(ProductsAssembler::map);
    }
}
