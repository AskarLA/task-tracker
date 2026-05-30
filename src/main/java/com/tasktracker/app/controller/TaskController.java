package com.tasktracker.app.controller;

import com.tasktracker.app.dto.TaskRequest;
import com.tasktracker.app.dto.TaskResponse;
import com.tasktracker.app.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/project/{id}")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(
            @PathVariable("id") Long projectId,
            @RequestParam(value = "sortBy", required = false) String sortBy) {
        return ResponseEntity.ok(taskService.getTasksByProjectId(projectId, sortBy));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<TaskResponse>> getTasksByUser(@PathVariable("id") Long assigneeId) {
        return ResponseEntity.ok(taskService.getTasksByAssigneeId(assigneeId));
    }

    @PatchMapping("/{id}/advance")
    public ResponseEntity<TaskResponse> advanceTaskStatus(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.advanceTaskStatus(id));
    }

    @PatchMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<TaskResponse> assignTaskToUser(
            @PathVariable Long taskId,
            @PathVariable Long userId) {
        return ResponseEntity.ok(taskService.assignTaskToUser(taskId, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
