package com.vishal.queryTrack.services;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.UserQueryCountResponse;

public interface AdminService {
    List<CategoryResponse> getAllCategories();
    CategoryResponse getCategoryById(UUID id);
    CategoryResponse addCategory(CategoryRequest request);
    CategoryResponse updateCategory(UUID id, CategoryRequest request);
    void deleteCategory(UUID id);
    AdminQuerySummaryResponse getAllQuerySummaries(int page, int size);
    AdminQueryResponse getQueryById(UUID queryId);
    List<UserQueryCountResponse> getQueryCounts(List<UUID> userIds);
    long deleteQueriesByUserId(UUID userId);
}
