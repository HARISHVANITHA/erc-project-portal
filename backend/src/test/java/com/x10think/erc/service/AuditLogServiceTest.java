package com.x10think.erc.service;

import com.x10think.erc.dto.response.AuditLogDTO;
import com.x10think.erc.entity.*;
import com.x10think.erc.repository.ProjectRepository;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The most important test in this suite: confirms the Phase 11 finding
 * stays fixed. PAYMENT_STATUS_CHANGE audit entries store real payment
 * values in previousValue/newValue - if this filter ever regresses, BD and
 * Technical would be able to read payment status through the audit log
 * even though every other code path correctly hides it from them.
 */
@SpringBootTest
class AuditLogServiceTest {

    @Autowired private AuditLogService auditLogService;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private TestFixtures fixtures;

    @Test
    void accountsCanSeePaymentStatusChangeEntries() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Employee accounts = fixtures.employee("ACC" + System.nanoTime() % 100000, EmployeeRole.ACCOUNTS);
        Project project = activeProject(bd);

        auditLogService.record(accounts, project, "PAYMENT_STATUS_CHANGE", "NOT_APPLICABLE", "COMPLETE", null);

        List<AuditLogDTO> log = auditLogService.listForProject(project.getId(), accounts);

        assertTrue(log.stream().anyMatch(e -> e.action().equals("PAYMENT_STATUS_CHANGE")));
    }

    @Test
    void businessDevelopmentNeverSeesPaymentStatusChangeEntries() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Employee accounts = fixtures.employee("ACC" + System.nanoTime() % 100000, EmployeeRole.ACCOUNTS);
        Project project = activeProject(bd);
        auditLogService.record(accounts, project, "PAYMENT_STATUS_CHANGE", "NOT_APPLICABLE", "COMPLETE", null);
        auditLogService.record(bd, project, "STATUS_CHANGE", "FOLLOWING_UP", "CONFIRMED", null);

        List<AuditLogDTO> log = auditLogService.listForProject(project.getId(), bd);

        assertTrue(log.stream().anyMatch(e -> e.action().equals("STATUS_CHANGE")), "non-payment entries still visible");
        assertTrue(log.stream().noneMatch(e -> e.action().equals("PAYMENT_STATUS_CHANGE")),
                "PAYMENT_STATUS_CHANGE must never reach a BD caller");
    }

    @Test
    void technicalNeverSeesPaymentStatusChangeEntriesEitherOnceProjectIsVisibleToThem() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Employee technical = fixtures.employee("TECH" + System.nanoTime() % 100000, EmployeeRole.TECHNICAL);
        Employee accounts = fixtures.employee("ACC" + System.nanoTime() % 100000, EmployeeRole.ACCOUNTS);
        Project project = fixtures.activeCompletePaymentProject(bd); // visible to Technical
        auditLogService.record(accounts, project, "PAYMENT_STATUS_CHANGE", "PENDING", "COMPLETE", null);

        List<AuditLogDTO> log = auditLogService.listForProject(project.getId(), technical);

        assertTrue(log.stream().noneMatch(e -> e.action().equals("PAYMENT_STATUS_CHANGE")));
    }

    @Test
    void technicalCannotViewHistoryForAProjectNotYetVisibleToThem() {
        Employee bd = fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
        Employee technical = fixtures.employee("TECH" + System.nanoTime() % 100000, EmployeeRole.TECHNICAL);
        Project project = fixtures.followingUpProject(bd); // not active, not paid - not visible to Technical

        assertThrows(AccessDeniedException.class,
                () -> auditLogService.listForProject(project.getId(), technical));
    }

    private Project activeProject(Employee bd) {
        Project p = fixtures.followingUpProject(bd);
        p.setStatus(ProjectStatus.ACTIVE);
        p.setDrecCode("DREC " + p.getId());
        return projectRepository.save(p);
    }
}
