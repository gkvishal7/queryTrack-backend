package com.vishal.queryTrack.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishal.queryTrack.dto.ApiResponse;
import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.services.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/queries")
    public ResponseEntity<ApiResponse<AdminQuerySummaryResponse>> getAllQuerySummaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {
        return ResponseEntity.ok(new ApiResponse<>("Query summaries fetched successfully.", adminService.getAllQuerySummaries(page, size)));
    }

    @GetMapping("/queries/{queryId}")
    public ResponseEntity<ApiResponse<AdminQueryResponse>> getQueryById(@PathVariable UUID queryId) {
        return ResponseEntity.ok(new ApiResponse<>("Query fetched successfully.", adminService.getQueryById(queryId)));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(new ApiResponse<>("Categories fetched successfully.", adminService.getAllCategories()));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable UUID id) {
        return ResponseEntity.ok(new ApiResponse<>("Category fetched successfully.", adminService.getCategoryById(id)));
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<CategoryResponse>> addCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>("Category added successfully.", adminService.addCategory(request)));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(new ApiResponse<>("Category updated successfully.", adminService.updateCategory(id, request)));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCategory(@PathVariable UUID id) {
        adminService.deleteCategory(id);
        return ResponseEntity.ok(new ApiResponse<>("Category deleted successfully.", null));
    }
}
