package com.vishal.queryTrack.mapper;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.models.Category;

public class CategoryMapper {

    public static CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getName())
                .categoryIcon(category.getIcon())
                .categoryDescription(category.getDescription())
                .build();
    }

    public static Category toCategory(CategoryRequest request) {
        return Category.builder()
                .name(request.getName())
                .icon(request.getIcon())
                .description(request.getDescription())
                .build();
    }

    public static void updateCategoryFromRequest(CategoryRequest request, Category category) {
        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
    }
}
