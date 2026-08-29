package com.x10think.erc.service;

import com.x10think.erc.dto.response.ProjectDetailDTO_Accounts;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.repository.NotificationRepository;
import com.x10think.erc.repository.ProjectRepository;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PaymentServiceTest {

    @Autowired private PaymentService paymentService;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private TestFixtures fixtures;

    private Employee accounts() {
        return fixtures.employee("ACC" + System.nanoTime() % 100000, EmployeeRole.ACCOUNTS);
    }

    private Employee bd() {
        return fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
    }

    private Project activeProject() {
        Project p = fixtures.followingUpProject(bd());
        p.setStatus(ProjectStatus.ACTIVE);
        p.setDrecCode("DREC " + p.getId());
        return projectRepository.save(p);
    }

    @Test
    void cannotSetPaymentStatusOnAProjectThatIsNotYetActive() {
        Project project = fixtures.followingUpProject(bd()); // still FOLLOWING_UP
        Employee accounts = accounts();

        assertThrows(InvalidStateTransitionException.class,
                () -> paymentService.setPaymentStatus(project.getId(), PaymentRecordStatus.PENDING, accounts));
    }

    @Test
    void firstPaymentDecisionCanGoDirectlyToComplete() {
        Project project = activeProject();
        Employee accounts = accounts();

        ProjectDetailDTO_Accounts result = paymentService.setPaymentStatus(
                project.getId(), PaymentRecordStatus.COMPLETE, accounts);

        assertEquals("COMPLETE", result.paymentStatus());
    }

    @Test
    void cannotMovePaymentBackwardsFromCompleteToPending() {
        Project project = activeProject();
        Employee accounts = accounts();
        paymentService.setPaymentStatus(project.getId(), PaymentRecordStatus.COMPLETE, accounts);

        assertThrows(InvalidStateTransitionException.class,
                () -> paymentService.setPaymentStatus(project.getId(), PaymentRecordStatus.PENDING, accounts));
    }

    @Test
    void completingPaymentNotifiesTechnicalOnly() {
        Project project = activeProject();
        Employee accounts = accounts();

        paymentService.setPaymentStatus(project.getId(), PaymentRecordStatus.COMPLETE, accounts);

        var notifications = notificationRepository.findAll().stream()
                .filter(n -> n.getProject().getId().equals(project.getId()))
                .toList();
        assertEquals(1, notifications.size());
        assertEquals(EmployeeRole.TECHNICAL, notifications.get(0).getRecipientRole());
    }

    @Test
    void markingCompleteMakesTheProjectVisibleToTechnicalsQuery() {
        Project project = activeProject();
        paymentService.setPaymentStatus(project.getId(), PaymentRecordStatus.COMPLETE, accounts());

        var visible = projectRepository.findByStatusAndPaymentStatusOrderByActivatedAtDesc(
                ProjectStatus.ACTIVE, ProjectPaymentStatus.COMPLETE);

        assertTrue(visible.stream().anyMatch(p -> p.getId().equals(project.getId())));
    }
}
