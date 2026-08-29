package com.x10think.erc.repository;

import com.x10think.erc.entity.ProjectFollowup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectFollowupRepository extends JpaRepository<ProjectFollowup, Long> {
    // Chronological history for a project's detail view (spec section 9)
    List<ProjectFollowup> findByProjectIdOrderByCreatedAtAsc(Long projectId);
}
