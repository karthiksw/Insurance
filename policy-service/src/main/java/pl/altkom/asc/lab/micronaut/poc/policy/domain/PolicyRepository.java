package pl.altkom.asc.lab.micronaut.poc.policy.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    Optional<Policy> findByNumber(String number);

    Policy save(Policy policy);
}
