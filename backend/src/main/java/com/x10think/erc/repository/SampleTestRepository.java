package com.x10think.erc.repository;

import com.x10think.erc.entity.SampleTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SampleTestRepository extends JpaRepository<SampleTest, Long> {
    List<SampleTest> findBySampleId(Long sampleId);
}
