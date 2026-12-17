package com.example.employees.repository;

import com.example.employees.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Spring Data генерує запит автоматично за назвою методу
    List<Employee> findByDepartmentId(Long departmentId);
}
