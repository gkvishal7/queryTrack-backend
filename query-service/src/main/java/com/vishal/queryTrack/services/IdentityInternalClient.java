package com.vishal.queryTrack.services;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;

public interface IdentityInternalClient {
    List<InternalUserSummaryResponse> getUserSummaries(List<UUID> userIds);
}
