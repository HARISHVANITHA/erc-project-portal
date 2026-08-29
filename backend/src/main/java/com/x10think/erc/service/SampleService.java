package com.x10think.erc.service;

import com.x10think.erc.dto.request.SampleCreateRequestDTO;
import com.x10think.erc.dto.request.SampleUpdateRequestDTO;
import com.x10think.erc.dto.response.SampleDTO;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.SampleMapper;
import com.x10think.erc.repository.EmployeeRepository;
import com.x10think.erc.repository.ProjectRepository;
import com.x10think.erc.repository.SampleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Technical's sample workflow (spec section 21). One Project -> Many
 * Samples, enforced by the FK on samples.project_id (Phase 2) - this
 * service just adds the business rule on top: samples can only be logged
 * once the project is both ACTIVE and payment-COMPLETE, i.e. genuinely
 * visible to Technical (spec section 20), not merely activated by BD.
 */
@Service
@RequiredArgsConstructor
public class SampleService {

    private final ProjectRepository projectRepository;
    private final SampleRepository sampleRepository;
    private final EmployeeRepository employeeRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public SampleDTO createSample(Long projectId, SampleCreateRequestDTO request, Employee technician) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        if (project.getStatus() != ProjectStatus.ACTIVE || project.getPaymentStatus() != ProjectPaymentStatus.COMPLETE) {
            throw new InvalidStateTransitionException(
                    "Samples can only be logged once this project's payment has been completed");
        }

        int existingCount = sampleRepository.findByProjectId(projectId).size();
        String sampleCode = project.getDrecCode() + "-S" + String.format("%03d", existingCount + 1);

        Employee assigned = request.assignedEmployeeId() != null
                ? employeeRepository.findById(request.assignedEmployeeId()).orElse(technician)
                : technician; // defaults to whoever is logging the sample

        Sample sample = sampleRepository.save(Sample.builder()
                .sampleCode(sampleCode)
                .project(project)
                .description(request.description())
                .collectionDate(request.collectionDate())
                .notes(request.notes())
                .assignedEmployee(assigned)
                .build());

        auditLogService.record(technician, project, "SAMPLE_CREATED", null, sampleCode, null);

        return SampleMapper.toDto(sample);
    }

    @Transactional(readOnly = true)
    public List<SampleDTO> listByProject(Long projectId) {
        return sampleRepository.findByProjectId(projectId).stream().map(SampleMapper::toDto).toList();
    }

    /** Flat list across every project currently visible to Technical (spec section 20). */
    @Transactional(readOnly = true)
    public List<SampleDTO> listVisibleToTechnical() {
        return projectRepository
                .findByStatusAndPaymentStatusOrderByActivatedAtDesc(ProjectStatus.ACTIVE, ProjectPaymentStatus.COMPLETE)
                .stream()
                .flatMap(p -> sampleRepository.findByProjectId(p.getId()).stream())
                .map(SampleMapper::toDto)
                .toList();
    }

    @Transactional
    public SampleDTO updateSample(Long sampleId, SampleUpdateRequestDTO request, Employee technician) {
        Sample sample = sampleRepository.findById(sampleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + sampleId));

        if (request.status() != null) {
            sample.setStatus(SampleStatus.valueOf(request.status()));
        }
        if (request.notes() != null) {
            sample.setNotes(request.notes());
        }
        if (request.assignedEmployeeId() != null) {
            employeeRepository.findById(request.assignedEmployeeId()).ifPresent(sample::setAssignedEmployee);
        }

        sampleRepository.save(sample);
        auditLogService.record(technician, sample.getProject(), "SAMPLE_UPDATED", null, sample.getStatus().name(), null);

        return SampleMapper.toDto(sample);
    }
}
