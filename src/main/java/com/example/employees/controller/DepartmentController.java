package com.example.employees.controller;

import com.example.employees.dto.Dtos.DepartmentRequest;
import com.example.employees.dto.Dtos.DepartmentResponse;
import com.example.employees.dto.Dtos.EmployeeResponse;
import com.example.employees.model.Department;
import com.example.employees.repository.DepartmentRepository;
import com.example.employees.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentRepository departmentRepository, EmployeeService employeeService) {
        this.departmentRepository = departmentRepository;
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream()
                .map(d -> new DepartmentResponse(d.getId(), d.getName())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest request) {
        Department saved = departmentRepository.save(new Department(request.name()));
        return new DepartmentResponse(saved.getId(), saved.getName());
    }

    // Список співробітників відділу
    @GetMapping("/{id}/employees")
    public List<EmployeeResponse> getEmployees(@PathVariable Long id) {
        return employeeService.findByDepartment(id);
    }
    private Department find(Long id) { return departmentRepository.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Department not found")); }
    @GetMapping("/{id}") public DepartmentResponse get(@PathVariable Long id) { var d=find(id); return new DepartmentResponse(d.getId(), d.getName()); }
    @PutMapping("/{id}") public DepartmentResponse update(@PathVariable Long id,@Valid @RequestBody DepartmentRequest request) { var d=find(id); d.setName(request.name()); d=departmentRepository.save(d); return new DepartmentResponse(d.getId(), d.getName()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { var d=find(id); departmentRepository.delete(d); }
}
