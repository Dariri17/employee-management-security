package com.example.employees.controller;

import com.example.employees.dto.Dtos.ProjectRequest;
import com.example.employees.dto.Dtos.ProjectResponse;
import com.example.employees.model.Project;
import com.example.employees.repository.ProjectRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projectRepository;

    public ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @GetMapping
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream()
                .map(p -> new ProjectResponse(p.getId(), p.getName(), p.getDescription())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
        Project saved = projectRepository.save(new Project(request.name(), request.description()));
        return new ProjectResponse(saved.getId(), saved.getName(), saved.getDescription());
    }
    private Project find(Long id) { return projectRepository.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Project not found")); }
    @GetMapping("/{id}") public ProjectResponse get(@PathVariable Long id) { var d=find(id); return new ProjectResponse(d.getId(), d.getName(), d.getDescription()); }
    @PutMapping("/{id}") public ProjectResponse update(@PathVariable Long id,@Valid @RequestBody ProjectRequest request) { var d=find(id); d.setName(request.name()); d.setDescription(request.description()); d=projectRepository.save(d); return new ProjectResponse(d.getId(), d.getName(), d.getDescription()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { var d=find(id); projectRepository.delete(d); }
}
