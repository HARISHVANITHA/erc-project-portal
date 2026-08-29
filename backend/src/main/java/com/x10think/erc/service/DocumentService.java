package com.x10think.erc.service;

import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidFileException;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.repository.DocumentRepository;
import com.x10think.erc.repository.ProjectRepository;
import com.x10think.erc.repository.QuotationRepository;
import com.x10think.erc.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

/**
 * Backs the authenticated document download endpoint (spec section 38) -
 * the frontend never sees a filesystem path, only a document id resolved
 * through here.
 *
 * Access is authorized per role using the SAME visibility rule each
 * department's own project list already uses, rather than a separate
 * document-specific policy: BD always (they own the quotation workflow),
 * Accounts once the project is ACTIVE (matches their Project list, spec
 * section 16), Technical once the project is ACTIVE and payment is
 * COMPLETE (matches their Project list, spec section 20). Reusing the same
 * condition means "can I see this project" and "can I see its quotation
 * PDF" can never silently disagree.
 */
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final QuotationRepository quotationRepository;
    private final ProjectRepository projectRepository;
    private final StorageService storageService;

    public record DownloadableFile(Resource resource, String originalFilename, String contentType) {
    }

    @Transactional(readOnly = true)
    public DownloadableFile load(Long documentId, Employee requester) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        Quotation quotation = quotationRepository.findByDocumentId(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        Project project = projectRepository.findByQuotationId(quotation.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        assertCanAccess(project, requester);

        try {
            Resource resource = storageService.load(document.getStoragePath());
            return new DownloadableFile(resource, document.getOriginalFilename(), document.getContentType());
        } catch (IOException e) {
            throw new InvalidFileException("Could not load the requested document");
        }
    }

    private void assertCanAccess(Project project, Employee requester) {
        boolean allowed = switch (requester.getRole()) {
            case BUSINESS_DEVELOPMENT, ADMIN -> true;
            case ACCOUNTS -> project.getStatus() == ProjectStatus.ACTIVE;
            case TECHNICAL -> project.getStatus() == ProjectStatus.ACTIVE
                    && project.getPaymentStatus() == ProjectPaymentStatus.COMPLETE;
        };

        if (!allowed) {
            throw new AccessDeniedException("You do not have access to this document yet");
        }
    }
}
