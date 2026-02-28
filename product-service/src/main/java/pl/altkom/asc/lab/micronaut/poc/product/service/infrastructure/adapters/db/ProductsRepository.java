package pl.altkom.asc.lab.micronaut.poc.product.service.infrastructure.adapters.db;

import io.reactivex.Flowable;
import io.reactivex.Maybe;
import io.reactivex.Single;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import pl.altkom.asc.lab.micronaut.poc.product.service.domain.Product;
import pl.altkom.asc.lab.micronaut.poc.product.service.domain.Products;
import reactor.adapter.rxjava.RxJava2Adapter;

import java.util.List;

@Repository
public class ProductsRepository implements Products {

    private final ReactiveMongoTemplate mongoTemplate;

    public ProductsRepository(ReactiveMongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Single<Product> add(Product product) {
        return RxJava2Adapter.monoToSingle(
                mongoTemplate.save(product)
        );
    }

    @Override
    public Single<List<Product>> findAll() {
        return RxJava2Adapter.fluxToFlowable(
                mongoTemplate.findAll(Product.class)
        ).toList();
    }

    @Override
    public Maybe<Product> findOne(String productCode) {
        Query query = new Query(Criteria.where("code").is(productCode));
        return RxJava2Adapter.monoToMaybe(
                mongoTemplate.findOne(query, Product.class)
        );
    }
}

// Made with Bob
