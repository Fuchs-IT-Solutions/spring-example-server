package com.fuchsitsolutions.taskmanager.service;

import com.fuchsitsolutions.taskmanager.dto.request.CreateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.response.CategoryDetailResponse;
import com.fuchsitsolutions.taskmanager.dto.response.CategoryResponse;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.exception.DuplicateResourceException;
import com.fuchsitsolutions.taskmanager.exception.ResourceNotFoundException;
import com.fuchsitsolutions.taskmanager.mapper.CategoryMapper;
import com.fuchsitsolutions.taskmanager.mapper.TaskMapper;
import com.fuchsitsolutions.taskmanager.model.Category;
import com.fuchsitsolutions.taskmanager.repository.CategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final TaskMapper taskMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper, TaskMapper taskMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories");
        return categoryRepository.findAll().stream()
            .map(categoryMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDetailResponse getCategoryById(Long id) {
        log.debug("Fetching category with id: {}", id);
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        List<TaskResponse> tasks = category.getTasks().stream()
            .map(taskMapper::toResponse)
            .toList();

        CategoryDetailResponse response = new CategoryDetailResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.getCreatedAt(),
            tasks
        );

        log.info("Category with id {} fetched successfully", id);
        return response;
    }

    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.debug("Creating category with name: {}", request.name());

        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category", "name", request.name());
        }

        Category category = categoryMapper.toEntity(request);
        Category savedCategory = categoryRepository.save(category);

        log.info("Category created with id: {}", savedCategory.getId());
        return categoryMapper.toResponse(savedCategory);
    }

    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        log.debug("Updating category with id: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        if (request.name() != null && !request.name().equals(category.getName())) {
            if (categoryRepository.existsByName(request.name())) {
                throw new DuplicateResourceException("Category", "name", request.name());
            }
        }

        categoryMapper.updateEntity(request, category);
        Category updatedCategory = categoryRepository.save(category);

        log.info("Category with id {} updated successfully", id);
        return categoryMapper.toResponse(updatedCategory);
    }

    public void deleteCategory(Long id) {
        log.debug("Deleting category with id: {}", id);

        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        categoryRepository.delete(category);
        log.info("Category with id {} deleted successfully", id);
    }

}
