package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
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
    public ResponseEntity<GenericResponse<List<AdminUserSummaryResponse>>> getAllUserSummaries(@RequestParam(defaultValue = "0") int page,
                                                                                              @RequestParam(defaultValue = "10") int size) {
        logger.info("Received request to get paginated user summaries for admin view. Page: {}, Size: {}", page, size);
        List<AdminUserSummaryResponse> userSummaries = adminService.getAllUserSummaries(page, size);
        logger.info("Successfully fetched {} user summaries.", userSummaries.size());
        GenericResponse<List<AdminUserSummaryResponse>> response = new GenericResponse<>("User summaries fetched successfully.", userSummaries);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/queries")
    public ResponseEntity<GenericResponse<List<AdminQuerySummaryResponse>>> getAllQuerySummaries(@RequestParam(defaultValue = "0") int page,
                                                                                              @RequestParam(defaultValue = "3") int size) {
        logger.info("Received request to get paginated user summaries for admin view. Page: {}, Size: {}", page, size);
        List<AdminQuerySummaryResponse> userSummaries = adminService.getAllQuerySummaries(page, size);
        logger.info("Successfully fetched {} query summaries.", userSummaries.size());
        GenericResponse<List<AdminQuerySummaryResponse>> response = new GenericResponse<>("Query summaries fetched successfully.", userSummaries);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/queries/{queryId}")
    public ResponseEntity<GenericResponse<AdminQueryResponse>> getQueryById(@PathVariable UUID queryId) {
        logger.info("Received request to get query by ID: {}", queryId);
        AdminQueryResponse queryResponse = adminService.getQueryById(queryId);
        logger.info("Successfully fetched query with ID: {}", queryId);
        GenericResponse<AdminQueryResponse> response = new GenericResponse<>("Query fetched successfully.", queryResponse);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<GenericResponse<String>> deleteUser(@PathVariable UUID userId) {
        if (userId == null) {
            logger.error("User ID is null in delete request.");
            return ResponseEntity.badRequest().body(new GenericResponse<>("User ID cannot be Empty", null));
        }
        logger.info("Delete user request received for userId: {}", userId);
        String message = adminService.deleteUser(userId);
        logger.info("User deletion completed for userId: {}", userId);

        GenericResponse<String> genericResponse = new GenericResponse<>(message, null);

        return ResponseEntity.ok(genericResponse);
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
