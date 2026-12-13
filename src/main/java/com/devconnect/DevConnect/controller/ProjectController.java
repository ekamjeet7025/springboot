package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.ProjectPatchDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> searchBySkill(@RequestParam String skill) {
        return service.searchBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO create(@RequestBody ProjectRequestDTO request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replace(@PathVariable Long id, @RequestBody ProjectRequestDTO request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO patch(@PathVariable Long id, @RequestBody ProjectPatchDTO request) {
        return service.patch(id, request);
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponseDTO> findByDeveloper(@PathVariable Long developerId) {
        return service.findByDeveloper(developerId);
    }
}
