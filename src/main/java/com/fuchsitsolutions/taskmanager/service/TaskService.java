package com.fuchsitsolutions.taskmanager.service;

import com.fuchsitsolutions.taskmanager.dto.request.CreateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.mapper.TaskMapper;
import com.fuchsitsolutions.taskmanager.model.Category;
import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import com.fuchsitsolutions.taskmanager.repository.CategoryRepository;
import com.fuchsitsolutions.taskmanager.repository.TaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, CategoryRepository categoryRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(TaskStatus status) {
        log.debug("Fetching all tasks, status filter: {}", status);

        List<Task> tasks = status != null
            ? taskRepository.findByStatus(status)
            : taskRepository.findAll();

        return tasks.stream()
            .map(taskMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        log.debug("Fetching task with id: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        log.info("Task with id {} fetched successfully", id);
        return taskMapper.toResponse(task);
    }

    public TaskResponse createTask(CreateTaskRequest request) {
        log.debug("Creating task with title: {}", request.title());

        Task task = taskMapper.toEntity(request);

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));
            task.setCategory(category);
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task created with id: {}", savedTask.getId());

        return taskMapper.toResponse(savedTask);
    }

    public TaskResponse updateTask(Long id, UpdateTaskRequest request) {
        log.debug("Updating task with id: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));
            task.setCategory(category);
        }

        taskMapper.updateEntity(request, task);
        Task updatedTask = taskRepository.save(task);

        log.info("Task with id {} updated successfully", id);
        return taskMapper.toResponse(updatedTask);
    }

    public TaskResponse updateTaskStatus(Long id, TaskStatus newStatus) {
        log.debug("Updating task {} status to: {}", id, newStatus);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        task.setStatus(newStatus);
        Task updatedTask = taskRepository.save(task);

        log.info("Task with id {} status updated to {}", id, newStatus);
        return taskMapper.toResponse(updatedTask);
    }

    public void deleteTask(Long id) {
        log.debug("Deleting task with id: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        taskRepository.delete(task);
        log.info("Task with id {} deleted successfully", id);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByCategory(Long categoryId) {
        log.debug("Fetching tasks for category: {}", categoryId);

        categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));

        return taskRepository.findByCategoryId(categoryId).stream()
            .map(taskMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks() {
        log.debug("Fetching overdue tasks");

        return taskRepository.findByDueDateBefore(LocalDate.now()).stream()
            .map(taskMapper::toResponse)
            .toList();
    }

}
