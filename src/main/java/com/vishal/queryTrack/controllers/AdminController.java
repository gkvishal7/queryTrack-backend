package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.services.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<GenericResponse<List<AdminUserSummaryResponse>>> getAllUserSummaries() {
        logger.info("Received request to get all user summaries for admin view.");
        List<AdminUserSummaryResponse> userSummaries = adminService.getAllUserSummaries();
        logger.info("Successfully fetched {} user summaries.", userSummaries.size());
        GenericResponse<List<AdminUserSummaryResponse>> response = new GenericResponse<>("User summaries fetched successfully.", userSummaries);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories")
    public ResponseEntity<GenericResponse<List<CategoryResponse>>> getAllCategories() {
        logger.info("Received request to get all categories.");
        List<CategoryResponse> categories = adminService.getAllCategories();
        logger.info("Successfully fetched {} categories.", categories.size());
        GenericResponse<List<CategoryResponse>> response = new GenericResponse<>("Categories fetched successfully.", categories);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<GenericResponse<CategoryResponse>> getCategoryById(@PathVariable UUID id) {
        logger.info("Received request to get category by ID: {}", id);
        CategoryResponse category = adminService.getCategoryById(id);
        logger.info("Successfully fetched category with ID: {}", id);
        GenericResponse<CategoryResponse> response = new GenericResponse<>("Category fetched successfully.", category);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/categories")
    public ResponseEntity<GenericResponse<CategoryResponse>> addCategory(@RequestBody CategoryRequest request) {
        logger.info("Received request to add new category: {}", request.getName());
        CategoryResponse newCategory = adminService.addCategory(request);
        logger.info("Successfully added category with ID: {}", newCategory.getId());
        GenericResponse<CategoryResponse> response = new GenericResponse<>("Category added successfully.", newCategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<GenericResponse<CategoryResponse>> updateCategory(@PathVariable UUID id, @RequestBody CategoryRequest request) {
        logger.info("Received request to update category ID: {}", id);
        CategoryResponse updatedCategory = adminService.updateCategory(id, request);
        logger.info("Successfully updated category with ID: {}", updatedCategory.getId());
        GenericResponse<CategoryResponse> response = new GenericResponse<>("Category updated successfully.", updatedCategory);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<GenericResponse<String>> deleteCategory(@PathVariable UUID id) {
        logger.info("Received request to delete category ID: {}", id);
        adminService.deleteCategory(id);
        logger.info("Successfully deleted category with ID: {}", id);
        GenericResponse<String> response = new GenericResponse<>("Category deleted successfully.", null);
        return ResponseEntity.ok(response);
    }
}
