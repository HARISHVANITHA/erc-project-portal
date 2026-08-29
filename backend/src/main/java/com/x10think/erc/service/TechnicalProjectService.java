package com.x10think.erc.service;

import com.x10think.erc.dto.response.ProjectSummaryDTO_Technical;
import com.x10think.erc.entity.ProjectPaymentStatus;
import com.x10think.erc.entity.ProjectStatus;
import com.x10think.erc.mapper.ProjectMapper;
import com.x10think.erc.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Technical's Project list (spec section 20) - the payment-status-filtered
 * query defined on ProjectRepository back in Phase 2 finally gets used here.
 * No payment field is read into any DTO this service returns; the filter is
 * applied entirely inside the repository query.
 */
@Service
@RequiredArgsConstructor
public class TechnicalProjectService {

    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_Technical> listVisible() {
        return projectRepository
                .findByStatusAndPaymentStatusOrderByActivatedAtDesc(ProjectStatus.ACTIVE, ProjectPaymentStatus.COMPLETE)
                .stream()
                .map(ProjectMapper::toTechnicalSummary)
                .toList();
    }
}
