package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    private Developer requireDeveloper(Long id) {
        return developers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Unknown developer"));
    }

    private DeveloperResponseDTO response(Developer developer) {
        return new DeveloperResponseDTO(developer.getDeveloperId(), developer.getName(),
                developer.getEmail(), developer.getPhoneNumber(), developer.getBio(), developer.getCity(),
                developer.getYearsOfExperience(), developer.getGithubInURL(), developer.getLinkedInURL(),
                developer.getSkills().stream().map(Skill::getSkillId).sorted().toList(),
                developer.getCreatedAt(), developer.getUpdatedAt());
    }

    @Override
    public List<DeveloperResponseDTO> findAll() {
        return developers.findAll().stream().map(this::response).toList();
    }

    @Override
    public DeveloperResponseDTO findById(Long id) {
        return response(requireDeveloper(id));
    }

    @Override
    public List<DeveloperResponseDTO> searchBySkill(String skill) {
        return developers.findDevelopersBySkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO create(DeveloperRequestDTO request) {
        return save(new Developer(), request);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replace(Long id, DeveloperRequestDTO request) {
        return save(requireDeveloper(id), request);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patch(Long id, DeveloperPatchDTO patch) {
        Developer developer = requireDeveloper(id);
        DeveloperResponseDTO old = response(developer);
        DeveloperRequestDTO merged = new DeveloperRequestDTO(
                patch.name() == null ? old.name() : patch.name(),
                patch.email() == null ? old.email() : patch.email(),
                patch.phoneNumber() == null ? old.phoneNumber() : patch.phoneNumber(),
                patch.bio() == null ? old.bio() : patch.bio(),
                patch.city() == null ? old.city() : patch.city(),
                patch.yearsOfExperience() == null ? old.yearsOfExperience() : patch.yearsOfExperience(),
                patch.gitHubUrl() == null ? old.gitHubUrl() : patch.gitHubUrl(),
                patch.linkedInUrl() == null ? old.linkedInUrl() : patch.linkedInUrl(),
                patch.skillIds() == null ? old.skillIds() : patch.skillIds());
        return save(developer, merged);
    }

    private DeveloperResponseDTO save(Developer developer, DeveloperRequestDTO request) {
        if (blank(request.name()) || blank(request.email()) || blank(request.phoneNumber())
                || blank(request.bio()) || request.yearsOfExperience() != null
                && (request.yearsOfExperience() < 0 || request.yearsOfExperience() > 60)) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid developer details");
        }
        if (developer.getDeveloperId() == null
                && developers.existsByEmailOrPhoneNumber(request.email(), request.phoneNumber())) {
            throw new ResponseStatusException(CONFLICT, "Email or phone already registered");
        }

        var ids = new LinkedHashSet<Long>();
        if (request.skillIds() != null) {
            ids.addAll(request.skillIds());
        }
        if (ids.contains(null)) {
            throw new ResponseStatusException(BAD_REQUEST, "Null skill ID");
        }
        List<Skill> resolved = skills.findAllById(ids);
        if (resolved.size() != ids.size()) {
            throw new ResponseStatusException(NOT_FOUND, "Unknown skill");
        }

        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.gitHubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setSkills(resolved);
        try {
            return response(developers.saveAndFlush(developer));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof java.sql.SQLException sql
                    && "23505".equals(sql.getSQLState())) {
                throw new ResponseStatusException(CONFLICT, "Duplicate developer details", exception);
            }
            throw new ResponseStatusException(BAD_REQUEST, "Invalid developer details", exception);
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
