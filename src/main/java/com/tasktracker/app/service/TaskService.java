package com.tasktracker.app.service;

import com.tasktracker.app.dto.TaskRequest;
import com.tasktracker.app.dto.TaskResponse;
import java.util.List;

public interface TaskService {
    TaskResponse createTask(TaskRequest request);
    TaskResponse getTaskById(Long id);
    List<TaskResponse> getTasksByProjectId(Long projectId, String sortBy);
    List<TaskResponse> getTasksByAssigneeId(Long assigneeId);
    TaskResponse advanceTaskStatus(Long id);
    TaskResponse assignTaskToUser(Long taskId, Long userId);
    void deleteTask(Long id);
}
