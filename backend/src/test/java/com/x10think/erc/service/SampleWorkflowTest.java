package com.x10think.erc.service;

import com.x10think.erc.dto.request.SampleCreateRequestDTO;
import com.x10think.erc.dto.request.SampleTestCreateRequestDTO;
import com.x10think.erc.dto.request.SampleTestUpdateRequestDTO;
import com.x10think.erc.dto.response.SampleDTO;
import com.x10think.erc.dto.response.SampleTestDTO;
import com.x10think.erc.entity.Employee;
import com.x10think.erc.entity.EmployeeRole;
import com.x10think.erc.entity.Project;
import com.x10think.erc.entity.TestType;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/** Covers spec sections 21-22: sample/test creation and the automatic
 *  status promotion (PENDING -> IN_TESTING -> COMPLETED). */
@SpringBootTest
class SampleWorkflowTest {

    @Autowired private SampleService sampleService;
    @Autowired private SampleTestService sampleTestService;
    @Autowired private TestFixtures fixtures;

    private Employee technical() {
        return fixtures.employee("TECH" + System.nanoTime() % 100000, EmployeeRole.TECHNICAL);
    }

    @Test
    void cannotLogASampleBeforePaymentIsComplete() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Project project = fixtures.followingUpProject(bd); // not ACTIVE, not paid
        Employee technical = technical();

        assertThrows(InvalidStateTransitionException.class, () ->
                sampleService.createSample(project.getId(),
                        new SampleCreateRequestDTO("Core sample", null, null, null), technical));
    }

    @Test
    void sampleCodeIsPrefixedWithTheProjectsDrecCode() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Project project = fixtures.activeCompletePaymentProject(bd);
        Employee technical = technical();

        SampleDTO sample = sampleService.createSample(project.getId(),
                new SampleCreateRequestDTO("Core sample", null, null, null), technical);

        assertTrue(sample.sampleCode().startsWith(project.getDrecCode() + "-S"));
        assertEquals("PENDING", sample.status());
    }

    @Test
    void loggingTheFirstTestMovesTheSampleToInTesting() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Project project = fixtures.activeCompletePaymentProject(bd);
        Employee technical = technical();
        TestType testType = fixtures.testType();
        SampleDTO sample = sampleService.createSample(project.getId(),
                new SampleCreateRequestDTO("Core sample", null, null, null), technical);

        sampleTestService.createTest(sample.id(),
                new SampleTestCreateRequestDTO(testType.getId(), null, null, null), technical);

        SampleDTO updated = sampleService.listByProject(project.getId()).get(0);
        assertEquals("IN_TESTING", updated.status());
    }

    @Test
    void sampleAutomaticallyCompletesOnceEveryTestIsCompleted() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Project project = fixtures.activeCompletePaymentProject(bd);
        Employee technical = technical();
        TestType testType = fixtures.testType();
        SampleDTO sample = sampleService.createSample(project.getId(),
                new SampleCreateRequestDTO("Core sample", null, null, null), technical);
        SampleTestDTO test = sampleTestService.createTest(sample.id(),
                new SampleTestCreateRequestDTO(testType.getId(), null, null, null), technical);

        sampleTestService.updateTest(test.id(), new SampleTestUpdateRequestDTO("COMPLETED", "All good"), technical);

        SampleDTO updated = sampleService.listByProject(project.getId()).get(0);
        assertEquals("COMPLETED", updated.status());
    }
}
