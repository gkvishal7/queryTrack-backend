package com.vishal.queryTrack.mapper;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Category;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;

import java.time.LocalDateTime;

public class QueryMapper {

    public static QueryResponse toQueryResponse(Query query) {
        return QueryResponse.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .description(query.getDescription())
                .status(query.getStatus())
                .category(query.getCategory())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .emailId(query.getUser().getEmailId())
                .build();
    }

    public static QuerySummaryResponse toQuerySummaryResponse(Query query) {
        return QuerySummaryResponse.builder()
                .queryId(query.getId())
                .title(query.getTitle())
                .status(query.getStatus())
                .category(query.getCategory())
                .priority(query.getPriority())
                .dateTime(query.getQueryIssueDate())
                .build();
    }

    public static Query toQuery(QueryRequest request, User user) {
        Query query = new Query();
        query.setQueryIssueDate(LocalDateTime.now());
        query.setTitle(request.getTitle());
        query.setDescription(request.getDescription());
        query.setCategory(Category.valueOf(request.getCategory().toUpperCase()));
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        query.setStatus(QueryStatus.OPEN);
        query.setUser(user);
        return query;
    }
}
