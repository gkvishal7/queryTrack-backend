package com.vishal.queryTrack.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;
import com.vishal.queryTrack.services.IdentityInternalClient;

@Service
public class IdentityInternalClientImpl implements IdentityInternalClient {

    private final RestClient restClient;
    private final String internalApiKey;

    public IdentityInternalClientImpl(RestClient.Builder builder,
                                      @Value("${services.identity.base-url}") String identityServiceBaseUrl,
                                      @Value("${internal.api-key}") String internalApiKey) {
        this.restClient = builder.baseUrl(identityServiceBaseUrl).build();
        this.internalApiKey = internalApiKey;
    }

    @Override
    public List<InternalUserSummaryResponse> getUserSummaries(List<UUID> userIds) {
        try {
            List<InternalUserSummaryResponse> response = restClient.post()
                    .uri("/api/internal/users/summaries")
                    .header("X-Internal-Service-Key", internalApiKey)
                    .body(userIds)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<InternalUserSummaryResponse>>() {});
            return response == null ? List.of() : response;
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to fetch user summaries from identity-service", ex);
        }
    }
}
