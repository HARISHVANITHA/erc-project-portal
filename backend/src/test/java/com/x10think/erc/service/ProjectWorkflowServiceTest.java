package com.x10think.erc.service;

import com.x10think.erc.dto.request.FollowUpRequestDTO;
import com.x10think.erc.dto.response.FollowUpDTO;
import com.x10think.erc.dto.response.ProjectDetailDTO_BD;
import com.x10think.erc.entity.Employee;
import com.x10think.erc.entity.EmployeeRole;
import com.x10think.erc.entity.Project;
import com.x10think.erc.entity.ProjectStatus;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.repository.NotificationRepository;
import com.x10think.erc.repository.ProjectRepository;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers spec section 46 (state-transition validation) end to end against
 * real repositories/H2, not mocks - the transition rules are the highest-
 * risk logic in the whole app (an incorrect one corrupts business state).
 */
@SpringBootTest
class ProjectWorkflowServiceTest {

    @Autowired private ProjectWorkflowService workflowService;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private TestFixtures fixtures;

    private Employee bd() {
        return fixtures.employee("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);
    }

    @Test
    void newQuotationProjectStartsAsFollowingUp() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);

        assertEquals(ProjectStatus.FOLLOWING_UP, project.getStatus());
    }

    @Test
    void followUpHistoryIsAppendOnlyAndChronological() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);

        workflowService.addFollowUp(project.getId(),
                new FollowUpRequestDTO(LocalDate.now(), "First contact"), employee);
        List<FollowUpDTO> result = workflowService.addFollowUp(project.getId(),
                new FollowUpRequestDTO(LocalDate.now().plusDays(3), "Second contact"), employee);

        assertEquals(2, result.size());
        assertEquals("First contact", result.get(0).reason());
        assertEquals("Second contact", result.get(1).reason());
    }

    @Test
    void cannotAddAFollowUpOnceClosed() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);
        workflowService.changeStatus(project.getId(), ProjectStatus.CLOSED, employee);

        assertThrows(InvalidStateTransitionException.class,
                () -> workflowService.addFollowUp(project.getId(),
                        new FollowUpRequestDTO(LocalDate.now(), "Too late"), employee));
    }

    @Test
    void confirmingGeneratesADrecCodeStartingWithDrecPrefix() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);

        ProjectDetailDTO_BD result = workflowService.changeStatus(project.getId(), ProjectStatus.CONFIRMED, employee);

        assertNotNull(result.drecCode());
        assertTrue(result.drecCode().startsWith("DREC "));
        assertEquals("CONFIRMED", result.status());
    }

    @Test
    void cannotConfirmAnAlreadyClosedProject() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);
        workflowService.changeStatus(project.getId(), ProjectStatus.CLOSED, employee);

        assertThrows(InvalidStateTransitionException.class,
                () -> workflowService.changeStatus(project.getId(), ProjectStatus.CONFIRMED, employee));
    }

    @Test
    void cannotActivateAProjectThatWasNeverConfirmed() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);

        assertThrows(InvalidStateTransitionException.class,
                () -> workflowService.activate(project.getId(), employee));
    }

    @Test
    void activatingWritesNotificationsForAccountsAndTechnical() {
        Employee employee = bd();
        Project project = fixtures.followingUpProject(employee);
        workflowService.changeStatus(project.getId(), ProjectStatus.CONFIRMED, employee);

        ProjectDetailDTO_BD result = workflowService.activate(project.getId(), employee);

        assertEquals("ACTIVE", result.status());
        assertEquals(2, notificationRepository.findAll().stream()
                .filter(n -> n.getProject().getId().equals(project.getId()))
                .count());
    }

    /**
     * Spec section 12/47: two "simultaneous" confirmations must never
     * produce the same DREC code. Fires many concurrent confirmations
     * against distinct projects and asserts every resulting code is unique -
     * the real regression this guards against is a future refactor that
     * replaces the AUTO_INCREMENT-based generation with an app-level
     * max()+1 read, which would be vulnerable to exactly this race.
     */
    @Test
    void concurrentConfirmationsNeverProduceDuplicateDrecCodes() throws InterruptedException {
        Employee employee = bd();
        int concurrency = 20;
        List<Project> projects = java.util.stream.IntStream.range(0, concurrency)
                .mapToObj(i -> fixtures.followingUpProject(employee))
                .toList();

        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(concurrency);
        java.util.List<java.util.concurrent.Future<String>> futures = new java.util.ArrayList<>();
        for (Project p : projects) {
            futures.add(pool.submit(() ->
                    workflowService.changeStatus(p.getId(), ProjectStatus.CONFIRMED, employee).drecCode()));
        }

        java.util.Set<String> codes = new java.util.HashSet<>();
        for (var future : futures) {
            codes.add(future.get());
        }
        pool.shutdown();

        assertEquals(concurrency, codes.size(), "every concurrently confirmed project must get a unique DREC code");
    }
}
