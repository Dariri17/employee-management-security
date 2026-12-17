package com.example.employees.controller;

import com.example.employees.dto.Dtos.EmployeeRequest;
import com.example.employees.dto.Dtos.EmployeeResponse;
import com.example.employees.service.EmployeeService;
import jakarta.validation.Valid;
import com.example.employees.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    private final UserRepository users;
    public EmployeeController(EmployeeService service, UserRepository users) {
        this.users = users;
        this.service = service;
    }

    private Long owner(Authentication a) { return users.findByUsername(a.getName()).orElseThrow().id; }
    private boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN")); }
    @GetMapping
    public List<EmployeeResponse> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request, Authentication a) {
        return service.create(request, owner(a));
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request, Authentication a) {
        return service.update(id, request, owner(a), admin(a));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Додавання співробітника до проєкту
    @PostMapping("/{employeeId}/projects/{projectId}")
    public EmployeeResponse addToProject(@PathVariable Long employeeId, @PathVariable Long projectId, Authentication a) {
        return service.addToProject(employeeId, projectId, owner(a), admin(a));
    }
}
