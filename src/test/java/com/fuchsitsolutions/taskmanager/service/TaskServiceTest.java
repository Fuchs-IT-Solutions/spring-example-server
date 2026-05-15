package com.fuchsitsolutions.taskmanager.service;

import com.fuchsitsolutions.taskmanager.dto.request.CreateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.mapper.TaskMapper;
import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import com.fuchsitsolutions.taskmanager.repository.CategoryRepository;
import com.fuchsitsolutions.taskmanager.repository.TaskRepository;
import com.fuchsitsolutions.taskmanager.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private TaskService taskService;

    private User user;
    private Task task;
    private TaskResponse taskResponse;

    @BeforeEach
    void setUp() {
        user = User.builder()
            .id(42L)
            .username("alice")
            .email("alice@example.local")
            .passwordHash("$2a$12$abcdefghijklmnopqrstuv")
            .roles(Set.of(RoleName.USER))
            .enabled(true)
            .build();

        task = Task.builder()
            .id(1L)
            .title("Test Task")
            .description("Test Description")
            .status(TaskStatus.TODO)
            .dueDate(LocalDate.of(2026, 5, 15))
            .owner(user)
            .build();

        taskResponse = new TaskResponse(
            1L, "Test Task", "Test Description", TaskStatus.TODO,
            LocalDate.of(2026, 5, 15), null, null, null, null, "alice"
        );
    }

    @Test
    void testGetTaskById_OwnerSuccess() {
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByIdAndOwnerId(1L, 42L)).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals("Test Task", result.title());
        assertEquals("alice", result.ownerUsername());
        verify(taskRepository).findByIdAndOwnerId(1L, 42L);
    }

    @Test
    void testGetTaskById_NotFoundOrNotOwned() {
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByIdAndOwnerId(99L, 42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void testGetTaskById_AdminBypassesOwnership() {
        User admin = User.builder().id(1L).username("admin")
                .roles(Set.of(RoleName.ADMIN)).build();
        when(currentUserService.getCurrentUser()).thenReturn(admin);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse result = taskService.getTaskById(1L);

        assertNotNull(result);
        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).findByIdAndOwnerId(anyLong(), anyLong());
    }

    @Test
    void testCreateTask_AssignsCurrentUserAsOwner() {
        CreateTaskRequest request = new CreateTaskRequest(
            "New Task", "Description", LocalDate.of(2026, 5, 20), null, TaskStatus.TODO
        );

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskMapper.toEntity(request)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse result = taskService.createTask(request);

        assertNotNull(result);
        assertEquals("Test Task", result.title());
        verify(taskRepository).save(argThat(t -> t.getOwner() != null && t.getOwner().getId().equals(42L)));
    }

    @Test
    void testUpdateTaskStatus_OwnerSuccess() {
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByIdAndOwnerId(1L, 42L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse result = taskService.updateTaskStatus(1L, TaskStatus.DONE);

        assertNotNull(result);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testDeleteTask_OwnerSuccess() {
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByIdAndOwnerId(1L, 42L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void testDeleteTask_NotFoundForNonOwner() {
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(taskRepository.findByIdAndOwnerId(99L, 42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(99L));
    }
}
