package com.vishal.queryTrack.dto;

import java.time.LocalDateTime;

import com.vishal.queryTrack.models.enums.QueryStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Query {

    private Long queryId;  
    private LocalDateTime queryDateTime;
    private String queryTitle;
    private String queryDescription;
    private QueryStatus queryStatus;
    private String username;
    private String emailId;

    
}
