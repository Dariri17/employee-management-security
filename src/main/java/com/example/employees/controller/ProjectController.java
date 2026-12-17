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
}
