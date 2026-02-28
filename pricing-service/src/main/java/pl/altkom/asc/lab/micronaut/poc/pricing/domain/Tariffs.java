package pl.altkom.asc.lab.micronaut.poc.pricing.domain;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Tariffs extends JpaRepository<Tariff, Long>  {

    Optional<Tariff> findByCode(String code);
    
    Tariff getByCode(String code);
}
