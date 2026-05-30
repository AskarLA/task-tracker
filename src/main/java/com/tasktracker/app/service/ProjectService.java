package com.tasktracker.app.service;

import com.tasktracker.app.dto.ProjectRequest;
import com.tasktracker.app.dto.ProjectResponse;
import java.util.List;

public interface ProjectService {
    ProjectResponse createProject(ProjectRequest request);
    List<ProjectResponse> getAllProjects();
    ProjectResponse getProjectById(Long id);
    void deleteProject(Long id);
}
