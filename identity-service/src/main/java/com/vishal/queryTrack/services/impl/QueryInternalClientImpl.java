package com.vishal.queryTrack.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.vishal.queryTrack.dto.ApiResponse;
import com.vishal.queryTrack.dto.response.UserQueryCountResponse;
import com.vishal.queryTrack.services.QueryInternalClient;

@Service
public class QueryInternalClientImpl implements QueryInternalClient {

    private final RestClient restClient;
    private final String internalApiKey;

    public QueryInternalClientImpl(RestClient.Builder builder,
                                   @Value("${services.query.base-url}") String queryServiceBaseUrl,
                                   @Value("${internal.api-key}") String internalApiKey) {
        this.restClient = builder.baseUrl(queryServiceBaseUrl).build();
        this.internalApiKey = internalApiKey;
    }

    @Override
    public List<UserQueryCountResponse> getQueryCounts(List<UUID> userIds) {
        try {
            List<UserQueryCountResponse> response = restClient.post()
                    .uri("/api/internal/users/query-counts")
                    .header("X-Internal-Service-Key", internalApiKey)
                    .body(userIds)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<UserQueryCountResponse>>() {});

            return response == null ? List.of() : response;
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to fetch query counts from query-service", ex);
        }
    }

    @Override
    public void deleteQueriesByUserId(UUID userId) {
        try {
            restClient.delete()
                    .uri("/api/internal/users/{userId}/queries", userId)
                    .header("X-Internal-Service-Key", internalApiKey)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new IllegalStateException("Unable to delete user queries in query-service", ex);
        }
    }
}
