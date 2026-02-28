package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.mock;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.domain.Offer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Primary
@Profile("test")
public class MockOfferRepository {

    private Map<String, Offer> map = new ConcurrentHashMap<>();

    public Offer save(Offer offer) {
        map.put(offer.getNumber(), offer);
        return offer;
    }

    public Offer getByNumber(String number) {
        return map.get(number);
    }

}
