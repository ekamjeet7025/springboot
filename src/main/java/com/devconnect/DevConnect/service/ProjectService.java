package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectPatchDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

public interface ProjectService {
    List<ProjectResponseDTO> findAll();

    ProjectResponseDTO findById(Long id);

    List<ProjectResponseDTO> searchBySkill(String skill);

    ProjectResponseDTO create(ProjectRequestDTO request);

    ProjectResponseDTO replace(Long id, ProjectRequestDTO request);

    ProjectResponseDTO patch(Long id, ProjectPatchDTO request);

    List<ProjectResponseDTO> findByDeveloper(Long developerId);
}
