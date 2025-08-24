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
    
    private long openQueries;
    private long inProgressQueries;
    private long resolvedQueries;
}
