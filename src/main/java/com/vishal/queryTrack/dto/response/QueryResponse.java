package com.vishal.queryTrack.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vishal.queryTrack.models.enums.Category;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QueryResponse {
    
    private UUID queryId;
    private String title;
    private String description;
    private QueryStatus status;
    private Category category;
    private Priority priority;
    private LocalDateTime dateTime;
    private String emailId;

}
