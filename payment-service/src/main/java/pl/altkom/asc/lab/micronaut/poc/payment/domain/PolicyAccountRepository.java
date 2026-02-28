package pl.altkom.asc.lab.micronaut.poc.payment.domain;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.altkom.asc.lab.micronaut.poc.payment.service.api.v1.PolicyAccountDto;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface PolicyAccountRepository extends JpaRepository<PolicyAccount, Long> {

    @EntityGraph(attributePaths = {"entries"})
    Optional<PolicyAccount> findByPolicyNumber(String policyNumber);

    @EntityGraph(attributePaths = {"entries"})
    @Query("FROM PolicyAccount p WHERE p.policyAccountNumber = :policyAccountNumber")
    Optional<PolicyAccount> findByPolicyAccountNumber(String policyAccountNumber);

    PolicyAccount save(PolicyAccount policyAccount);

    @Query("SELECT new pl.altkom.asc.lab.micronaut.poc.payment.service.api.v1.PolicyAccountDto(p.policyAccountNumber, p.policyNumber, p.created, p.updated) FROM PolicyAccount p")
    Collection<PolicyAccountDto> findAllDtos();
}
