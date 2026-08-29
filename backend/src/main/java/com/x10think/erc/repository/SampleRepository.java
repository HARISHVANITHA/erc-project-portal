package com.x10think.erc.repository;

import com.x10think.erc.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SampleRepository extends JpaRepository<Sample, Long> {
    List<Sample> findByProjectId(Long projectId);
    boolean existsBySampleCode(String sampleCode);
}
