package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeveloperResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public DeveloperResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponseDTO> searchBySkill(@RequestParam String skill) {
        return service.searchBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponseDTO create(@RequestBody DeveloperRequestDTO request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DeveloperResponseDTO replace(@PathVariable Long id, @RequestBody DeveloperRequestDTO request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponseDTO patch(@PathVariable Long id, @RequestBody DeveloperPatchDTO request) {
        return service.patch(id, request);
    }
}
