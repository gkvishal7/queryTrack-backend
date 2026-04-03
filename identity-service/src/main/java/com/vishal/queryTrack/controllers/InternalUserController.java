package com.vishal.queryTrack.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;
import com.vishal.queryTrack.services.AdminService;

@RestController
@RequestMapping("/api/internal/users")
@PreAuthorize("hasRole('INTERNAL_SERVICE')")
public class InternalUserController {

    private final AdminService adminService;

    public InternalUserController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/summaries")
    public ResponseEntity<List<InternalUserSummaryResponse>> getUserSummaries(@RequestBody List<UUID> userIds) {
        return ResponseEntity.ok(adminService.getUserSummaries(userIds));
    }
}
