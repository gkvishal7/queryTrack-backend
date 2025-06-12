package com.vishal.queryTrack.dto;

import jakarta.validation.constraints.NotBlank;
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
    @NotBlank(message = "Query title cannot be empty")
    private String queryTitle;

    @NotBlank(message = "Query description cannot be empty")
    private String queryDescription;

    private String queryStatus;
}
