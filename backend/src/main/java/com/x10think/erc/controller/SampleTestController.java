package com.x10think.erc.controller;

import com.x10think.erc.dto.request.SampleTestCreateRequestDTO;
import com.x10think.erc.dto.request.SampleTestUpdateRequestDTO;
import com.x10think.erc.dto.response.SampleTestDTO;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.SampleTestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SampleTestController {

    private final SampleTestService sampleTestService;

    @PostMapping("/api/samples/{sampleId}/tests")
    @PreAuthorize("hasRole('TECHNICAL')")
    public ResponseEntity<SampleTestDTO> create(
            @PathVariable Long sampleId,
            @Valid @RequestBody SampleTestCreateRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        SampleTestDTO dto = sampleTestService.createTest(sampleId, request, principal.getEmployee());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/api/samples/{sampleId}/tests")
    public List<SampleTestDTO> list(@PathVariable Long sampleId) {
        return sampleTestService.listBySample(sampleId);
    }

    @PutMapping("/api/sample-tests/{testId}")
    @PreAuthorize("hasRole('TECHNICAL')")
    public SampleTestDTO update(
            @PathVariable Long testId,
            @Valid @RequestBody SampleTestUpdateRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return sampleTestService.updateTest(testId, request, principal.getEmployee());
    }
}
