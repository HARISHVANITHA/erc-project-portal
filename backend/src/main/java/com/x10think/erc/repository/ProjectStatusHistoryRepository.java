package com.x10think.erc.repository;

import com.x10think.erc.entity.ProjectStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectStatusHistoryRepository extends JpaRepository<ProjectStatusHistory, Long> {
    List<ProjectStatusHistory> findByProjectIdOrderByChangedAtAsc(Long projectId);
}
