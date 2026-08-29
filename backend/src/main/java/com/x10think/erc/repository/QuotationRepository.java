package com.x10think.erc.repository;

import com.x10think.erc.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {
    // Traces a document back to its quotation for document-access authorization
    // (spec section 38) - see DocumentService.
    Optional<Quotation> findByDocumentId(Long documentId);
}
