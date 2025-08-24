package com.vishal.queryTrack.mapper;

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

    public static Category toCategory(CategoryRequest request) {
        return Category.builder()
                .name(request.getName())
                .icon(request.getIcon())
                .description(request.getDescription())
                .build();
    }

    public static void updateCategoryFromRequest(CategoryRequest request, Category category) {
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setDescription(request.getDescription());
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
