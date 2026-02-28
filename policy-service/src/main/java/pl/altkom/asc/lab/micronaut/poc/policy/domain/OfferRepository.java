package pl.altkom.asc.lab.micronaut.poc.policy.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    Offer getByNumber(String number);

    Offer save(Offer offer);
}


