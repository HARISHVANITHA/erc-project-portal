package com.x10think.erc.service;

import com.x10think.erc.dto.request.SampleTestCreateRequestDTO;
import com.x10think.erc.dto.request.SampleTestUpdateRequestDTO;
import com.x10think.erc.dto.response.SampleTestDTO;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.SampleTestMapper;
import com.x10think.erc.repository.SampleRepository;
import com.x10think.erc.repository.SampleTestRepository;
import com.x10think.erc.repository.TestTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Technical's testing workflow (spec section 22). One Sample -> Many Tests.
 * Test types are read from the test_types reference table (Phase 2 seed
 * data), so adding a new test type later is a data change, never a schema
 * or code change - satisfying the "extensible without redesign" requirement.
 */
@Service
@RequiredArgsConstructor
public class SampleTestService {

    private final SampleRepository sampleRepository;
    private final SampleTestRepository sampleTestRepository;
    private final TestTypeRepository testTypeRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public SampleTestDTO createTest(Long sampleId, SampleTestCreateRequestDTO request, Employee technician) {
        Sample sample = sampleRepository.findById(sampleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + sampleId));

        TestType testType = testTypeRepository.findById(request.testTypeId())
                .filter(TestType::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Unknown or inactive test type"));

        SampleTest test = sampleTestRepository.save(SampleTest.builder()
                .sample(sample)
                .testType(testType)
                .testingDate(request.testingDate())
                .employee(technician)
                .remarks(request.remarks())
                .build());

        // A sample that was still PENDING moves to IN_TESTING the moment its
        // first test is logged - keeps the sample-level status meaningful
        // without requiring a separate manual step.
        if (sample.getStatus() == SampleStatus.PENDING) {
            sample.setStatus(SampleStatus.IN_TESTING);
            sampleRepository.save(sample);
        }

        auditLogService.record(technician, sample.getProject(), "TEST_CREATED", null, testType.getLabel(), null);

        return SampleTestMapper.toDto(test);
    }

    @Transactional(readOnly = true)
    public List<SampleTestDTO> listBySample(Long sampleId) {
        return sampleTestRepository.findBySampleId(sampleId).stream().map(SampleTestMapper::toDto).toList();
    }

    @Transactional
    public SampleTestDTO updateTest(Long testId, SampleTestUpdateRequestDTO request, Employee technician) {
        SampleTest test = sampleTestRepository.findById(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));

        if (request.status() != null) {
            test.setStatus(SampleTestStatus.valueOf(request.status()));
        }
        if (request.remarks() != null) {
            test.setRemarks(request.remarks());
        }
        sampleTestRepository.save(test);

        // If every test on this sample is now COMPLETED, the sample itself
        // is done - promotes the sample status automatically rather than
        // requiring a separate manual "mark sample complete" action.
        Sample sample = test.getSample();
        List<SampleTest> allTests = sampleTestRepository.findBySampleId(sample.getId());
        boolean allCompleted = !allTests.isEmpty()
                && allTests.stream().allMatch(t -> t.getStatus() == SampleTestStatus.COMPLETED);
        if (allCompleted && sample.getStatus() != SampleStatus.COMPLETED) {
            sample.setStatus(SampleStatus.COMPLETED);
            sampleRepository.save(sample);
        }

        auditLogService.record(technician, sample.getProject(), "TEST_UPDATED", null, test.getStatus().name(), null);

        return SampleTestMapper.toDto(test);
    }
}
