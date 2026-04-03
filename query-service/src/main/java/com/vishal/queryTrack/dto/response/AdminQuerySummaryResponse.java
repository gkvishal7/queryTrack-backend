package com.vishal.queryTrack.dto.response;

import java.util.List;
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
public class AdminQuerySummaryResponse {
    private List<AdminQuerySummary> queries;
    private QueryStats queryStats;
}
