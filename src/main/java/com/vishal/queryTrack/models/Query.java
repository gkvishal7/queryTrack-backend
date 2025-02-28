package com.vishal.queryTrack.models;


import java.time.LocalDateTime;

import com.vishal.queryTrack.models.enums.QueryStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Query {
    
    private Long id;
    private LocalDateTime queryIssueDate;
    private String title;
    private String description;
    private QueryStatus status;
    private int userId;


}
