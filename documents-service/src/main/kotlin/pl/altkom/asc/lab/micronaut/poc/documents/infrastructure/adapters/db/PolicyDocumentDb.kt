package pl.altkom.asc.lab.micronaut.poc.documents.infrastructure.adapters.db

import pl.altkom.asc.lab.micronaut.poc.documents.infrastructure.annotations.RequiresJdbc
import pl.altkom.asc.lab.micronaut.poc.documents.domain.PolicyDocument
import pl.altkom.asc.lab.micronaut.poc.documents.domain.PolicyDocumentRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext
import kotlin.streams.toList

@Repository
@RequiresJdbc
open class PolicyDocumentDb(
        @PersistenceContext
        private val entityManager: EntityManager
) : PolicyDocumentRepository {

    @Transactional
    override fun add(document: PolicyDocument) {
        entityManager.persist(document)
    }

    @Transactional
    override fun findByPolicyNumber(policyNumber: String): List<PolicyDocument> {
        return entityManager
                .createQuery("from PolicyDocument t where t.policyNumber= :policyNumber", PolicyDocument::class.java)
                .setParameter("policyNumber", policyNumber)
                .resultStream
                .toList()

    }

}