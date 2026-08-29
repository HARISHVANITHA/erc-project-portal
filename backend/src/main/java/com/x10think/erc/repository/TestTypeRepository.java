package com.x10think.erc.repository;

import com.x10think.erc.entity.TestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestTypeRepository extends JpaRepository<TestType, Long> {
    List<TestType> findByActiveTrue();
}
