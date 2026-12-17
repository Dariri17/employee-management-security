package com.example.employees.service;

import com.example.employees.dto.Dtos.EmployeeRequest;
import com.example.employees.dto.Dtos.EmployeeResponse;
import com.example.employees.exception.ResourceNotFoundException;
import com.example.employees.model.Department;
import com.example.employees.model.Employee;
import com.example.employees.model.Project;
import com.example.employees.repository.DepartmentRepository;
import com.example.employees.repository.EmployeeRepository;
import com.example.employees.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           ProjectRepository projectRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return toResponse(getEmployee(id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByDepartment(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Відділ", departmentId);
        }
        return employeeRepository.findByDepartmentId(departmentId).stream()
                .map(this::toResponse).toList();
    }

    public EmployeeResponse create(EmployeeRequest request, Long ownerId) {
        Employee employee = new Employee();
        employee.setOwnerId(ownerId);
        apply(employee, request);
        Employee saved = employeeRepository.save(employee);
        log.info("Створено співробітника id={}", saved.getId());
        return toResponse(saved);
    }

    public EmployeeResponse update(Long id, EmployeeRequest request, Long ownerId, boolean admin) {
        Employee employee = getEmployee(id);
        checkOwner(employee, ownerId, admin);
        apply(employee, request);
        log.info("Оновлено співробітника id={}", id);
        return toResponse(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        Employee employee = getEmployee(id);
        employeeRepository.delete(employee);
        log.info("Видалено співробітника id={}", id);
    }

    public EmployeeResponse addToProject(Long employeeId, Long projectId, Long ownerId, boolean admin) {
        Employee employee = getEmployee(employeeId);
        checkOwner(employee, ownerId, admin);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Проєкт", projectId));
        employee.getProjects().add(project);
        log.info("Співробітника id={} додано до проєкту id={}", employeeId, projectId);
        return toResponse(employeeRepository.save(employee));
    }

    // ---------- допоміжні методи ----------

    private void checkOwner(Employee employee, Long ownerId, boolean admin) {
        if (!admin && !java.util.Objects.equals(employee.getOwnerId(), ownerId))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Only owner or admin may modify employee");
    }
    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Співробітника", id));
    }

    private void apply(Employee employee, EmployeeRequest request) {
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Відділ", request.departmentId()));
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPosition(request.position());
        employee.setSalary(request.salary());
        employee.setDepartment(department);
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPosition(),
                e.getSalary(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                e.getProjects().stream().map(Project::getName).collect(Collectors.toSet()));
    }
}
