package com.vishal.queryTrack.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vishal.queryTrack.models.enums.QueryStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QueryResponse {
    
    private UUID queryId;
    private String queryTitle;
    private String queryDescription;
    private QueryStatus queryStatus;
    private LocalDateTime queryDateTime;
    private String emailId;

}
