package com.vishal.queryTrack.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.vishal.queryTrack.models.enums.Department;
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
public class AdminQueryResponse {
    private UUID queryId;
    private String title;
    private String description;
    private QueryStatus status;
    private String categoryName;
    private Priority priority;
    private LocalDateTime dateTime;
    private String username;
    private Department department;
}
