package com.fuchsitsolutions.taskmanager.controller;

import com.fuchsitsolutions.taskmanager.dto.request.CreateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.response.CategoryDetailResponse;
import com.fuchsitsolutions.taskmanager.dto.response.CategoryResponse;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.service.CategoryService;
import com.fuchsitsolutions.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categories")
@PreAuthorize("isAuthenticated()")
public class CategoryController {

    private final CategoryService categoryService;
    private final TaskService taskService;

    public CategoryController(CategoryService categoryService, TaskService taskService) {
        this.categoryService = categoryService;
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        log.info("GET /api/v1/categories");
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDetailResponse> getCategoryById(@PathVariable Long id) {
        log.info("GET /api/v1/categories/{}", id);
        CategoryDetailResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        log.info("POST /api/v1/categories - name: {}", request.name());
        CategoryResponse createdCategory = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        log.info("PUT /api/v1/categories/{}", id);
        CategoryResponse updatedCategory = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        log.info("DELETE /api/v1/categories/{}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<List<TaskResponse>> getTasksByCategory(@PathVariable Long id) {
        log.info("GET /api/v1/categories/{}/tasks", id);
        List<TaskResponse> tasks = taskService.getTasksByCategory(id);
        return ResponseEntity.ok(tasks);
    }

}
