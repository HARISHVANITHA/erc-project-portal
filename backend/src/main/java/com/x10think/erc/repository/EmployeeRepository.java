package com.x10think.erc.repository;

import com.x10think.erc.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeCodeAndActiveTrue(String employeeCode);
    boolean existsByEmployeeCode(String employeeCode);
}
