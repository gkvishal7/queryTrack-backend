package com.vishal.queryTrack.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QueryRequest 
{
    private String queryTitle;
    private String queryDescription;
    private String queryStatus;
}
