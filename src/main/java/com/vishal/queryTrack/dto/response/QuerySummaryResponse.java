package com.vishal.queryTrack.dto.response;

import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class QuerySummaryResponse {
    private UUID queryId;
    private String title;
    private QueryStatus status;
    private String categoryName;
    private Priority priority;
    private LocalDateTime dateTime;
    private String emailId;
}
