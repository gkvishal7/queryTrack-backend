package com.vishal.queryTrack.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryStats {
    
    private long openQueriesCount;
    private long inProgressQueriesCount;
    private long resolvedQueriesCount;
}
