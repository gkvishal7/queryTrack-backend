package com.vishal.queryTrack.services;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;

public interface AdminService {
    List<AdminUserSummaryResponse> getAllUserSummaries(int page, int size);
    String deleteUser(UUID userId);
    List<InternalUserSummaryResponse> getUserSummaries(List<UUID> userIds);
}
