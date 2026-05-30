package com.tasktracker.app.service;

import com.tasktracker.app.dto.ProjectRequest;
import com.tasktracker.app.dto.ProjectResponse;
import com.tasktracker.app.entity.Project;
import com.tasktracker.app.exception.ResourceNotFoundException;
import com.tasktracker.app.mapper.TaskTrackerMapper;
import com.tasktracker.app.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskTrackerMapper mapper;

    @Autowired
    public ProjectServiceImpl(ProjectRepository projectRepository, TaskTrackerMapper mapper) {
        this.projectRepository = projectRepository;
        this.mapper = mapper;
    }

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        // Validate uniqueness of key if necessary, repository takes care of DB constraints
        if (projectRepository.findByProjectKey(request.getProjectKey()).isPresent()) {
            throw new IllegalArgumentException("Project key already exists: " + request.getProjectKey());
        }
        Project project = mapper.toEntity(request);
        Project saved = projectRepository.save(project);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return mapper.toResponse(project);
    }

    @Override
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }
}
