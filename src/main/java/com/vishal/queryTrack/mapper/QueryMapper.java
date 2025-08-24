package com.vishal.queryTrack.mapper;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummary;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.QuerySummary;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;

import java.time.LocalDateTime;
import java.util.List;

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
                .emailId(query.getUser().getEmailId())
                .build();
    }

    public static AdminQueryResponse toAdminQueryResponse(Query query) {
        return AdminQueryResponse.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .description(query.getDescription())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .username(query.getUser().getUsername())
                .department(query.getUser().getDepartment())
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
                .emailId(query.getUser().getEmailId())
                .build();
    }

    public static QuerySummaryResponse toQuerySummaryResponse(List<QuerySummary> queries, QueryStats stats) {

        return QuerySummaryResponse.builder()
                .queries(queries)
                .queryStats(stats)
                .build();
    }

    public static AdminQuerySummary toAdminQuerySummary(Query query) {
        return AdminQuerySummary.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .status(query.getStatus())
                .categoryName(query.getCategory().getName())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .emailId(query.getUser().getEmailId())
                .username(query.getUser().getUsername())
                .department(query.getUser().getDepartment().name())
                .build();
    }

    public static AdminQuerySummaryResponse toAdminQuerySummaryResponse(List<AdminQuerySummary> queries, QueryStats stats) {

        return AdminQuerySummaryResponse.builder()
                .queries(queries)
                .queryStats(stats)
                .build();
    }

    public static Query toQuery(QueryRequest request, User user, Category category) {
        Query query = new Query();
        query.setQueryIssueDate(LocalDateTime.now());
        query.setTitle(request.getTitle());
        query.setDescription(request.getDescription());
        query.setCategory(category);
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        query.setStatus(QueryStatus.OPEN);
        query.setUser(user);
        return query;
    }
}
