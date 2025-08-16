package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;

import java.util.List;
import java.util.UUID;

public interface AdminService {
    List<AdminUserSummaryResponse> getAllUserSummaries(int page, int size);
    List<CategoryResponse> getAllCategories();
    CategoryResponse getCategoryById(UUID id);
    CategoryResponse addCategory(CategoryRequest request);
    CategoryResponse updateCategory(UUID id, CategoryRequest request);
    void deleteCategory(UUID id);
    String deleteUser(UUID userId);
}
