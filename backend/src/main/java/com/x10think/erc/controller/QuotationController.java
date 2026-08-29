package com.x10think.erc.controller;

import com.x10think.erc.dto.request.QuotationCreateRequestDTO;
import com.x10think.erc.dto.response.QuotationResponseDTO;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.QuotationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Business Development only, per spec section 28. */
@RestController
@RequestMapping("/api/quotations")
@RequiredArgsConstructor
public class QuotationController {

    private final QuotationService quotationService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public ResponseEntity<QuotationResponseDTO> create(
            @Valid @ModelAttribute QuotationCreateRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        QuotationResponseDTO response = quotationService.createQuotation(request, principal.getEmployee());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
