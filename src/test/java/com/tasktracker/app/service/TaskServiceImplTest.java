package com.tasktracker.app.service;

import com.tasktracker.app.dto.TaskRequest;
import com.tasktracker.app.dto.TaskResponse;
import com.tasktracker.app.entity.Priority;
import com.tasktracker.app.entity.Project;
import com.tasktracker.app.entity.Task;
import com.tasktracker.app.entity.TaskStatus;
import com.tasktracker.app.entity.User;
import com.tasktracker.app.exception.ResourceNotFoundException;
import com.tasktracker.app.mapper.TaskTrackerMapper;
import com.tasktracker.app.pattern.observer.TaskCompletedEvent;
import com.tasktracker.app.pattern.strategy.DueDateSortStrategy;
import com.tasktracker.app.pattern.strategy.PrioritySortStrategy;
import com.tasktracker.app.pattern.strategy.TaskSortStrategy;
import com.tasktracker.app.repository.ProjectRepository;
import com.tasktracker.app.repository.TaskRepository;
import com.tasktracker.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TaskTrackerMapper mapper;
    private List<TaskSortStrategy> sortStrategies;
    private TaskServiceImpl taskService;

    private Project testProject;
    private User testUser;
    private Task testTask;

    @BeforeEach
    void setUp() {
        mapper = new TaskTrackerMapper();
        sortStrategies = Arrays.asList(new PrioritySortStrategy(), new DueDateSortStrategy());
        taskService = new TaskServiceImpl(
                taskRepository,
                projectRepository,
                userRepository,
                mapper,
                sortStrategies,
                eventPublisher
        );

        testProject = Project.builder()
                .id(1L)
                .name("Capstone Project")
                .projectKey("CAP")
                .description("Task Tracker")
                .build();

        testUser = User.builder()
                .id(2L)
                .username("john_doe")
                .email("john@example.com")
                .role("Developer")
                .build();

        testTask = Task.builder()
                .id(3L)
                .title("Implement Auth")
                .description("Write security layer")
                .status(TaskStatus.TODO)
                .priority(Priority.HIGH)
                .dueDate(LocalDate.of(2026, 6, 1))
                .project(testProject)
                .assignee(testUser)
                .build();
    }

    @Test
    void testCreateTask_Success() {
        TaskRequest request = TaskRequest.builder()
                .title("Implement Auth")
                .description("Write security layer")
                .priority(Priority.HIGH)
                .dueDate(LocalDate.of(2026, 6, 1))
                .projectId(1L)
                .assigneeId(2L)
                .build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(userRepository.findById(2L)).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task argument = invocation.getArgument(0);
            argument.setId(3L);
            return argument;
        });

        TaskResponse response = taskService.createTask(request);

        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertEquals("Implement Auth", response.getTitle());
        assertEquals(TaskStatus.TODO, response.getStatus());
        assertEquals(1L, response.getProjectId());
        assertEquals(2L, response.getAssigneeId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testGetTaskById_Found() {
        when(taskRepository.findById(3L)).thenReturn(Optional.of(testTask));

        TaskResponse response = taskService.getTaskById(3L);

        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertEquals("Implement Auth", response.getTitle());
    }

    @Test
    void testGetTaskById_NotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void testAdvanceTaskStatus_TodoToInProgress() {
        testTask.setStatus(TaskStatus.TODO);
        when(taskRepository.findById(3L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.advanceTaskStatus(3L);

        assertEquals(TaskStatus.IN_PROGRESS, response.getStatus());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void testAdvanceTaskStatus_InProgressToDone_PublishesEvent() {
        testTask.setStatus(TaskStatus.IN_PROGRESS);
        when(taskRepository.findById(3L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.advanceTaskStatus(3L);

        assertEquals(TaskStatus.DONE, response.getStatus());
        
        ArgumentCaptor<TaskCompletedEvent> eventCaptor = ArgumentCaptor.forClass(TaskCompletedEvent.class);
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
        assertEquals(testTask.getId(), eventCaptor.getValue().getTask().getId());
    }

    @Test
    void testGetTasksByProjectId_PrioritySorting() {
        Task lowTask = Task.builder()
                .id(4L)
                .title("Low Priority")
                .priority(Priority.LOW)
                .project(testProject)
                .build();

        Task highTask = Task.builder()
                .id(5L)
                .title("High Priority")
                .priority(Priority.HIGH)
                .project(testProject)
                .build();

        Task medTask = Task.builder()
                .id(6L)
                .title("Medium Priority")
                .priority(Priority.MEDIUM)
                .project(testProject)
                .build();

        List<Task> rawTasks = Arrays.asList(lowTask, highTask, medTask);

        when(projectRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.findByProjectId(1L)).thenReturn(rawTasks);

        List<TaskResponse> sortedResponses = taskService.getTasksByProjectId(1L, "priority");

        assertEquals(3, sortedResponses.size());
        assertEquals(Priority.HIGH, sortedResponses.get(0).getPriority());
        assertEquals(Priority.MEDIUM, sortedResponses.get(1).getPriority());
        assertEquals(Priority.LOW, sortedResponses.get(2).getPriority());
    }

    @Test
    void testGetTasksByProjectId_DueDateSorting() {
        Task date1 = Task.builder()
                .id(4L)
                .dueDate(LocalDate.of(2026, 6, 15))
                .project(testProject)
                .build();

        Task date2 = Task.builder()
                .id(5L)
                .dueDate(LocalDate.of(2026, 6, 5))
                .project(testProject)
                .build();

        Task dateNull = Task.builder()
                .id(6L)
                .dueDate(null)
                .project(testProject)
                .build();

        List<Task> rawTasks = Arrays.asList(date1, date2, dateNull);

        when(projectRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.findByProjectId(1L)).thenReturn(rawTasks);

        List<TaskResponse> sortedResponses = taskService.getTasksByProjectId(1L, "dueDate");

        assertEquals(3, sortedResponses.size());
        assertEquals(LocalDate.of(2026, 6, 5), sortedResponses.get(0).getDueDate());
        assertEquals(LocalDate.of(2026, 6, 15), sortedResponses.get(1).getDueDate());
        assertNull(sortedResponses.get(2).getDueDate());
    }

    @Test
    void testAssignTaskToUser() {
        when(taskRepository.findById(3L)).thenReturn(Optional.of(testTask));
        when(userRepository.findById(2L)).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        TaskResponse response = taskService.assignTaskToUser(3L, 2L);

        assertEquals(2L, response.getAssigneeId());
        verify(taskRepository, times(1)).save(testTask);
    }
}
