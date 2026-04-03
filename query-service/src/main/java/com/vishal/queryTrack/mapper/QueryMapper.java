package com.vishal.queryTrack.mapper;

import java.time.LocalDateTime;
import java.util.List;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummary;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.QuerySummary;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.security.UserPrincipal;

public class QueryMapper {

    public static QueryResponse toQueryResponse(Query query) {
        return QueryResponse.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .description(query.getDescription())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .emailId(query.getCreatedByEmail())
                .build();
    }

    public static AdminQueryResponse toAdminQueryResponse(Query query, InternalUserSummaryResponse userSummary) {
        return AdminQueryResponse.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .description(query.getDescription())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .username(userSummary == null ? query.getCreatedByEmail() : userSummary.getUsername())
                .department(userSummary == null ? null : userSummary.getDepartment())
                .build();
    }

    public static QuerySummary toQuerySummary(Query query) {
        return QuerySummary.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .emailId(query.getCreatedByEmail())
                .build();
    }

    public static QuerySummaryResponse toQuerySummaryResponse(List<QuerySummary> queries, QueryStats stats) {
        return QuerySummaryResponse.builder().queries(queries).queryStats(stats).build();
    }

    public static AdminQuerySummary toAdminQuerySummary(Query query, InternalUserSummaryResponse userSummary) {
        return AdminQuerySummary.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .emailId(query.getCreatedByEmail())
                .username(userSummary == null ? query.getCreatedByEmail() : userSummary.getUsername())
                .department(userSummary == null || userSummary.getDepartment() == null ? null : userSummary.getDepartment().name())
                .build();
    }

    public static AdminQuerySummaryResponse toAdminQuerySummaryResponse(List<AdminQuerySummary> queries, QueryStats stats) {
        return AdminQuerySummaryResponse.builder().queries(queries).queryStats(stats).build();
    }

    public static Query toQuery(QueryRequest request, UserPrincipal currentUser, Category category, LocalDateTime now) {
        Query query = new Query();
        query.setQueryIssueDate(now);
        query.setUpdatedAt(now);
        query.setTitle(request.getTitle());
        query.setDescription(request.getDescription());
        query.setCategory(category);
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        query.setStatus(QueryStatus.OPEN);
        query.setCreatedBy(currentUser.getId());
        query.setCreatedByEmail(currentUser.getEmailId());
        return query;
    }
}
