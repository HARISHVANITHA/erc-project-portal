package com.x10think.erc.service;

import com.x10think.erc.dto.request.QuotationCreateRequestDTO;
import com.x10think.erc.dto.response.QuotationResponseDTO;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidFileException;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.QuotationMapper;
import com.x10think.erc.repository.*;
import com.x10think.erc.storage.StorageService;
import com.x10think.erc.validation.PdfFileValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

/**
 * Implements spec section 7-8: quotation creation always produces exactly
 * one Project in FOLLOWING_UP status alongside it, in the same transaction,
 * so a quotation can never exist without its corresponding follow-up record
 * (spec section 45.1).
 */
@Service
@RequiredArgsConstructor
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final ProjectRepository projectRepository;
    private final DocumentRepository documentRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final StorageService storageService;
    private final AuditLogService auditLogService;

    @Value("${app.upload.max-size-bytes}")
    private long maxUploadSizeBytes;

    @Transactional
    public QuotationResponseDTO createQuotation(QuotationCreateRequestDTO request, Employee creator) {
        JobDescription jobDescription = jobDescriptionRepository.findById(request.getJobDescriptionId())
                .filter(JobDescription::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Unknown or inactive job description"));

        PdfFileValidator.validate(request.getFile(), maxUploadSizeBytes);

        StorageService.StoredFile stored;
        try {
            stored = storageService.store(request.getFile());
        } catch (IOException e) {
            throw new InvalidFileException("Could not save the uploaded file. Please try again.");
        }

        Document document = documentRepository.save(Document.builder()
                .storedFilename(stored.storedFilename())
                .originalFilename(request.getFile().getOriginalFilename())
                .contentType(request.getFile().getContentType())
                .sizeBytes(stored.sizeBytes())
                .storagePath(stored.storagePath())
                .uploadedBy(creator)
                .build());

        Quotation quotation = quotationRepository.save(Quotation.builder()
                .clientName(request.getClientName())
                .clientEmail(request.getClientEmail())
                .clientLocation(request.getClientLocation())
                .clientContact(request.getClientContact())
                .jobDescription(jobDescription)
                .document(document)
                .createdBy(creator)
                .build());

        // Default FOLLOWING_UP / NOT_APPLICABLE per entity @Builder.Default (spec section 45.1)
        Project project = projectRepository.save(Project.builder()
                .quotation(quotation)
                .build());

        auditLogService.record(creator, project, "QUOTATION_CREATED", null, ProjectStatus.FOLLOWING_UP.name(),
                "Quotation created for " + quotation.getClientName());

        return QuotationMapper.toDto(quotation, project);
    }
}
