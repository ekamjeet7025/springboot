package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.ProjectPatchDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers) {
        this.projects = projects;
        this.developers = developers;
    }

    private Project requireProject(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Unknown project"));
    }

    private ProjectResponseDTO response(Project project) {
        List<Long> ids = project.getMembers().stream()
                .map(member -> member.getDeveloper().getDeveloperId()).sorted().toList();
        return new ProjectResponseDTO(project.getProjectId(), project.getTitle(), project.getDescription(),
                project.getStatus(), project.getOwner().getDeveloperId(), ids,
                project.getCreatedAt(), project.getUpdatedAt());
    }

    @Override
    public List<ProjectResponseDTO> findAll() {
        return projects.findAll().stream().map(this::response).toList();
    }

    @Override
    public ProjectResponseDTO findById(Long id) {
        return response(requireProject(id));
    }

    @Override
    public List<ProjectResponseDTO> findByDeveloper(Long developerId) {
        if (!developers.existsById(developerId)) {
            throw new ResponseStatusException(NOT_FOUND, "Unknown developer");
        }
        return projects.findByDeveloper(developerId).stream().map(this::response).toList();
    }

    @Override
    public List<ProjectResponseDTO> searchBySkill(String skill) {
        return projects.findBySkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO create(ProjectRequestDTO request) {
        return save(new Project(), request);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replace(Long id, ProjectRequestDTO request) {
        return save(requireProject(id), request);
    }

    @Override
    @Transactional
    public ProjectResponseDTO patch(Long id, ProjectPatchDTO patch) {
        Project project = requireProject(id);
        ProjectResponseDTO old = response(project);
        ProjectRequestDTO merged = new ProjectRequestDTO(
                patch.title() == null ? old.title() : patch.title(),
                patch.description() == null ? old.description() : patch.description(),
                patch.status() == null ? old.status() : patch.status(),
                patch.ownerId() == null ? old.ownerId() : patch.ownerId(),
                patch.memberIds() == null ? old.memberIds() : patch.memberIds());
        return save(project, merged);
    }

    private ProjectResponseDTO save(Project project, ProjectRequestDTO request) {
        if (request.title() == null || request.title().isBlank() || request.title().length() > 255
                || request.description() == null || request.description().isBlank()
                || request.description().length() > 255 || request.status() == null || request.ownerId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid project details");
        }
        Developer owner = developers.findById(request.ownerId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Unknown owner"));
        List<Long> memberIds = request.memberIds() == null ? List.of() : request.memberIds();
        var additions = new LinkedHashSet<>(memberIds);
        if (additions.contains(null)) {
            throw new ResponseStatusException(BAD_REQUEST, "Null member ID");
        }
        if (additions.contains(request.ownerId()) || additions.size() != memberIds.size()) {
            throw new ResponseStatusException(CONFLICT, "Duplicate member or owner listed as member");
        }

        // Retain existing membership rows so role and join time survive edits.
        project.getMembers().removeIf(member -> !additions.remove(member.getDeveloper().getDeveloperId()));
        List<Developer> newMembers = developers.findAllById(additions);
        if (newMembers.size() != additions.size()) {
            throw new ResponseStatusException(NOT_FOUND, "Unknown member");
        }
        for (Developer developer : newMembers) {
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(developer);
            member.setMemberRole(MemberRole.CONTRIBUTOR);
            project.getMembers().add(member);
        }
        project.setOwner(owner);
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        project.touch();
        return response(projects.saveAndFlush(project));
    }
}
