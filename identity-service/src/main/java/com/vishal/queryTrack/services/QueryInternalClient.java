package com.vishal.queryTrack.services;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.dto.response.UserQueryCountResponse;

public interface QueryInternalClient {
    List<UserQueryCountResponse> getQueryCounts(List<UUID> userIds);
    void deleteQueriesByUserId(UUID userId);
}
