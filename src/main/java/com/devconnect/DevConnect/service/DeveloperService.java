package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;

import java.util.List;

public interface DeveloperService {
    List<DeveloperResponseDTO> findAll();

    DeveloperResponseDTO findById(Long id);

    List<DeveloperResponseDTO> searchBySkill(String skill);

    DeveloperResponseDTO create(DeveloperRequestDTO request);

    DeveloperResponseDTO replace(Long id, DeveloperRequestDTO request);

    DeveloperResponseDTO patch(Long id, DeveloperPatchDTO request);
}
