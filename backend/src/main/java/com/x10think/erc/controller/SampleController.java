package com.x10think.erc.controller;

import com.x10think.erc.dto.request.SampleCreateRequestDTO;
import com.x10think.erc.dto.request.SampleUpdateRequestDTO;
import com.x10think.erc.dto.response.SampleDTO;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.SampleService;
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
public class SampleController {

    private final SampleService sampleService;

    @PostMapping("/api/projects/{projectId}/samples")
    @PreAuthorize("hasRole('TECHNICAL')")
    public ResponseEntity<SampleDTO> create(
            @PathVariable Long projectId,
            @Valid @RequestBody SampleCreateRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        SampleDTO dto = sampleService.createSample(projectId, request, principal.getEmployee());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/api/projects/{projectId}/samples")
    public List<SampleDTO> listByProject(@PathVariable Long projectId) {
        return sampleService.listByProject(projectId);
    }

    // Flat view across every project currently visible to Technical (spec
    // section 20) - backs the "Sample of the Project" nav item without
    // requiring the technician to open each project individually first.
    @GetMapping("/api/technical/samples")
    @PreAuthorize("hasRole('TECHNICAL')")
    public List<SampleDTO> listVisible() {
        return sampleService.listVisibleToTechnical();
    }

    @PutMapping("/api/samples/{sampleId}")
    @PreAuthorize("hasRole('TECHNICAL')")
    public SampleDTO update(
            @PathVariable Long sampleId,
            @Valid @RequestBody SampleUpdateRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return sampleService.updateSample(sampleId, request, principal.getEmployee());
    }
}
