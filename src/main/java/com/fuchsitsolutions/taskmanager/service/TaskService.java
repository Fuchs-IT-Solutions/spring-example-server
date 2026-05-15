package com.fuchsitsolutions.taskmanager.service;

import com.fuchsitsolutions.taskmanager.dto.request.CreateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.mapper.TaskMapper;
import com.fuchsitsolutions.taskmanager.model.Category;
import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import com.fuchsitsolutions.taskmanager.repository.CategoryRepository;
import com.fuchsitsolutions.taskmanager.repository.TaskRepository;
import com.fuchsitsolutions.taskmanager.security.CurrentUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Task-Service mit Ownership-Filter.
 * <p>
 * Regel: USER sieht/ändert nur eigene Tasks. ADMIN und AUDITOR sehen alle.
 * Schreibend (Update/Delete/Status) auch ADMIN — AUDITOR ist read-only
 * (durchgesetzt via Method-Security in den Endpoints / Controller).
 * ISO 27001 A.5.18 (Access rights), A.8.3 (Information access restriction).
 */
@Slf4j
@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final TaskMapper taskMapper;
    private final CurrentUserService currentUserService;

    public TaskService(TaskRepository taskRepository,
                       CategoryRepository categoryRepository,
                       TaskMapper taskMapper,
                       CurrentUserService currentUserService) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.taskMapper = taskMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(TaskStatus status) {
        User current = currentUserService.getCurrentUser();
        boolean privileged = canSeeAll(current);
        log.debug("Fetching tasks: status={}, principal={}, privileged={}",
                status, current.getUsername(), privileged);

        List<Task> tasks;
        if (privileged) {
            tasks = status != null ? taskRepository.findByStatus(status) : taskRepository.findAll();
        } else {
            tasks = status != null
                    ? taskRepository.findByOwnerIdAndStatus(current.getId(), status)
                    : taskRepository.findByOwnerId(current.getId());
        }
        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        Task task = loadAndAuthorize(id);
        return taskMapper.toResponse(task);
    }

    public TaskResponse createTask(CreateTaskRequest request) {
        User current = currentUserService.getCurrentUser();
        log.debug("Creating task '{}' for user={}", request.title(), current.getUsername());

        Task task = taskMapper.toEntity(request);
        task.setOwner(current);

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));
            task.setCategory(category);
        }

        Task saved = taskRepository.save(task);
        log.info("Task created: id={}, owner={}", saved.getId(), current.getUsername());
        return taskMapper.toResponse(saved);
    }

    public TaskResponse updateTask(Long id, UpdateTaskRequest request) {
        Task task = loadAndAuthorize(id);

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));
            task.setCategory(category);
        }

        taskMapper.updateEntity(request, task);
        Task updated = taskRepository.save(task);
        log.info("Task updated: id={}", id);
        return taskMapper.toResponse(updated);
    }

    public TaskResponse updateTaskStatus(Long id, TaskStatus newStatus) {
        Task task = loadAndAuthorize(id);
        task.setStatus(newStatus);
        Task updated = taskRepository.save(task);
        log.info("Task status updated: id={}, status={}", id, newStatus);
        return taskMapper.toResponse(updated);
    }

    public void deleteTask(Long id) {
        Task task = loadAndAuthorize(id);
        taskRepository.delete(task);
        log.info("Task deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByCategory(Long categoryId) {
        categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));

        User current = currentUserService.getCurrentUser();
        List<Task> tasks = canSeeAll(current)
                ? taskRepository.findByCategoryId(categoryId)
                : taskRepository.findByOwnerIdAndCategoryId(current.getId(), categoryId);
        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks() {
        User current = currentUserService.getCurrentUser();
        List<Task> tasks = canSeeAll(current)
                ? taskRepository.findByDueDateBefore(LocalDate.now())
                : taskRepository.findByOwnerIdAndDueDateBefore(current.getId(), LocalDate.now());
        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    /**
     * Lädt eine Task und prüft Ownership. ADMIN/AUDITOR dürfen alle.
     * Wirft {@link ResourceNotFoundException} bei fehlenden Rechten — keine
     * Auskunft, ob die ID existiert (gegen Resource-Enumeration).
     */
    private Task loadAndAuthorize(Long id) {
        User current = currentUserService.getCurrentUser();
        if (canSeeAll(current)) {
            return taskRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        }
        return taskRepository.findByIdAndOwnerId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private boolean canSeeAll(User user) {
        return user.getRoles().contains(RoleName.ADMIN)
                || user.getRoles().contains(RoleName.AUDITOR);
    }
}
