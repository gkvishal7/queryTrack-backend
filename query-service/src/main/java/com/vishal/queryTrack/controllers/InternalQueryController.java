package com.vishal.queryTrack.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishal.queryTrack.dto.ApiResponse;
import com.vishal.queryTrack.dto.response.UserQueryCountResponse;
import com.vishal.queryTrack.services.AdminService;

@RestController
@RequestMapping("/api/internal/users")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalQueryController {

    private final AdminService adminService;

    public InternalQueryController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/query-counts")
    public ResponseEntity<List<UserQueryCountResponse>> getQueryCounts(@RequestBody List<UUID> userIds) {
        return ResponseEntity.ok(adminService.getQueryCounts(userIds));
    }

    @DeleteMapping("/{userId}/queries")
    public ResponseEntity<ApiResponse<String>> deleteQueriesByUserId(@PathVariable UUID userId) {
        long deletedCount = adminService.deleteQueriesByUserId(userId);
        return ResponseEntity.ok(new ApiResponse<>("Deleted " + deletedCount + " queries", null));
    }
}
