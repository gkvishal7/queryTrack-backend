package com.vishal.queryTrack.mapper;

import java.time.LocalDateTime;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.models.Category;

public class CategoryMapper {

    public static CategoryResponse toCategoryResponse(Category category, long queryCount) {
        return CategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getName())
                .categoryIcon(category.getIcon())
                .categoryDescription(category.getDescription())
                .queryCount(queryCount)
                .build();
    }

    public static Category toCategory(CategoryRequest request, LocalDateTime now) {
        return Category.builder()
                .name(request.getCategoryName())
                .icon(request.getCategoryIcon())
                .description(request.getCategoryDescription())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static void updateCategoryFromRequest(CategoryRequest request, Category category, LocalDateTime now) {
        category.setName(request.getCategoryName());
        category.setIcon(request.getCategoryIcon());
        category.setDescription(request.getCategoryDescription());
        category.setUpdatedAt(now);
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getName())
                .categoryIcon(category.getIcon())
                .categoryDescription(category.getDescription())
                .build();
    }
}
