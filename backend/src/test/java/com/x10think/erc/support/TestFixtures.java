package com.x10think.erc.support;

import com.x10think.erc.entity.*;
import com.x10think.erc.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Shared fixture builder so each test isn't re-writing the same
 * employee/job-description/quotation/project boilerplate. Every test that
 * needs data starts from here rather than from the Phase 2 seed migration
 * (which isn't run in the test profile - see test/resources/application.yml).
 */
@Component
public class TestFixtures {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private JobDescriptionRepository jobDescriptionRepository;
    @Autowired private DocumentRepository documentRepository;
    @Autowired private QuotationRepository quotationRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private TestTypeRepository testTypeRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public Employee employee(String code, EmployeeRole role) {
        return employeeRepository.save(Employee.builder()
                .employeeCode(code)
                .fullName(code + " Test User")
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .role(role)
                .active(true)
                .build());
    }

    public Employee inactiveEmployee(String code, EmployeeRole role) {
        return employeeRepository.save(Employee.builder()
                .employeeCode(code)
                .fullName(code + " Inactive User")
                .passwordHash(passwordEncoder.encode("ChangeMe123!"))
                .role(role)
                .active(false)
                .build());
    }

    public JobDescription jobDescription() {
        return jobDescriptionRepository.save(JobDescription.builder()
                .code("SPT")
                .label("Standard Penetration Test (SPT)")
                .active(true)
                .build());
    }

    public TestType testType() {
        return testTypeRepository.save(TestType.builder()
                .code("MOISTURE_CONTENT")
                .label("Moisture Content")
                .active(true)
                .build());
    }

    public Document document(Employee uploadedBy) {
        return documentRepository.save(Document.builder()
                .storedFilename("test-file.pdf")
                .originalFilename("quotation.pdf")
                .contentType("application/pdf")
                .sizeBytes(1024)
                .storagePath("/tmp/test-file.pdf")
                .uploadedBy(uploadedBy)
                .build());
    }

    /** A fresh Quotation + Project pair, project defaults to FOLLOWING_UP. */
    public Project followingUpProject(Employee bdEmployee) {
        JobDescription jd = jobDescription();
        Document doc = document(bdEmployee);
        Quotation quotation = quotationRepository.save(Quotation.builder()
                .clientName("Acme Constructions")
                .clientEmail("client@acme.test")
                .clientLocation("Chennai")
                .clientContact("+91 98765 43210")
                .jobDescription(jd)
                .document(doc)
                .createdBy(bdEmployee)
                .build());
        return projectRepository.save(Project.builder().quotation(quotation).build());
    }

    /** A project already ACTIVE with payment COMPLETE - the state Technical work depends on. */
    public Project activeCompletePaymentProject(Employee bdEmployee) {
        Project project = followingUpProject(bdEmployee);
        project.setStatus(ProjectStatus.ACTIVE);
        project.setPaymentStatus(ProjectPaymentStatus.COMPLETE);
        project.setDrecCode("DREC " + project.getId());
        return projectRepository.save(project);
    }
}
