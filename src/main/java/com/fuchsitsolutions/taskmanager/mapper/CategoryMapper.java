package com.fuchsitsolutions.taskmanager.mapper;

import com.fuchsitsolutions.taskmanager.dto.request.CreateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.request.UpdateCategoryRequest;
import com.fuchsitsolutions.taskmanager.dto.response.CategoryResponse;
import com.fuchsitsolutions.taskmanager.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.getCreatedAt()
        );
    }

    public Category toEntity(CreateCategoryRequest request) {
        return Category.builder()
            .name(request.name())
            .description(request.description())
            .build();
    }

    public void updateEntity(UpdateCategoryRequest request, Category category) {
        if (request.name() != null) {
            category.setName(request.name());
        }
        if (request.description() != null) {
            category.setDescription(request.description());
        }
    }

}
