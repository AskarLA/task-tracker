package com.tasktracker.app.service;

import com.tasktracker.app.dto.TaskRequest;
import com.tasktracker.app.dto.TaskResponse;
import com.tasktracker.app.entity.Project;
import com.tasktracker.app.entity.Task;
import com.tasktracker.app.entity.TaskStatus;
import com.tasktracker.app.entity.User;
import com.tasktracker.app.exception.ResourceNotFoundException;
import com.tasktracker.app.mapper.TaskTrackerMapper;
import com.tasktracker.app.pattern.observer.TaskCompletedEvent;
import com.tasktracker.app.pattern.strategy.TaskSortStrategy;
import com.tasktracker.app.repository.ProjectRepository;
import com.tasktracker.app.repository.TaskRepository;
import com.tasktracker.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskTrackerMapper mapper;
    private final List<TaskSortStrategy> sortStrategies;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository,
                           ProjectRepository projectRepository,
                           UserRepository userRepository,
                           TaskTrackerMapper mapper,
                           List<TaskSortStrategy> sortStrategies,
                           ApplicationEventPublisher eventPublisher) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.sortStrategies = sortStrategies;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public TaskResponse createTask(TaskRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
        
        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getAssigneeId()));
        }

        Task task = mapper.toEntity(request, project, assignee);
        task.setStatus(TaskStatus.TODO); // Default to TODO
        Task saved = taskRepository.save(task);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return mapper.toResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProjectId(Long projectId, String sortBy) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            for (TaskSortStrategy strategy : sortStrategies) {
                if (strategy.isApplicable(sortBy)) {
                    tasks = strategy.sort(tasks);
                    break;
                }
            }
        }
        return tasks.stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByAssigneeId(Long assigneeId) {
        if (!userRepository.existsById(assigneeId)) {
            throw new ResourceNotFoundException("User not found with id: " + assigneeId);
        }
        return taskRepository.findByAssigneeId(assigneeId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TaskResponse advanceTaskStatus(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        TaskStatus previousStatus = task.getStatus();
        TaskStatus nextStatus = previousStatus.next();
        task.setStatus(nextStatus);
        
        Task saved = taskRepository.save(task);

        // Publish event if transitioned to DONE
        if (previousStatus != TaskStatus.DONE && nextStatus == TaskStatus.DONE) {
            eventPublisher.publishEvent(new TaskCompletedEvent(this, saved));
        }

        return mapper.toResponse(saved);
    }

    @Override
    public TaskResponse assignTaskToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        task.setAssignee(user);
        Task saved = taskRepository.save(task);
        return mapper.toResponse(saved);
    }

    @Override
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }
}
