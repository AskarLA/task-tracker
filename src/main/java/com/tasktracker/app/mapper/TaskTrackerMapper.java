package com.tasktracker.app.mapper;

import com.tasktracker.app.dto.*;
import com.tasktracker.app.entity.Project;
import com.tasktracker.app.entity.Task;
import com.tasktracker.app.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TaskTrackerMapper {

    public User toEntity(UserRequest request) {
        if (request == null) return null;
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .role(request.getRole())
                .build();
    }

    public UserResponse toResponse(User entity) {
        if (entity == null) return null;
        return UserResponse.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .role(entity.getRole())
                .build();
    }

    public Project toEntity(ProjectRequest request) {
        if (request == null) return null;
        return Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .projectKey(request.getProjectKey())
                .build();
    }

    public ProjectResponse toResponse(Project entity) {
        if (entity == null) return null;
        return ProjectResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .projectKey(entity.getProjectKey())
                .build();
    }

    public Task toEntity(TaskRequest request, Project project, User assignee) {
        if (request == null) return null;
        return Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .project(project)
                .assignee(assignee)
                .build();
    }

    public TaskResponse toResponse(Task entity) {
        if (entity == null) return null;
        return TaskResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .priority(entity.getPriority())
                .dueDate(entity.getDueDate())
                .projectId(entity.getProject() != null ? entity.getProject().getId() : null)
                .assigneeId(entity.getAssignee() != null ? entity.getAssignee().getId() : null)
                .build();
    }
}
