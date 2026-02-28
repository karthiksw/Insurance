package pl.altkom.asc.lab.micronaut.poc.documents.api

import pl.altkom.asc.lab.micronaut.poc.documents.api.queries.finddocuments.FindDocumentsResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.jetbrains.annotations.NotNull

interface DocumentsOperations {

    @GetMapping("/{policyNumber}")
    fun find(@PathVariable @NotNull policyNumber: String): FindDocumentsResult

}
