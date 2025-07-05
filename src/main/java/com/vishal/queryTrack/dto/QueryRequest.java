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
    private String title;

    @NotBlank(message = "Query description cannot be empty")
    private String description;

    private String status;

    @NotBlank(message = "Query Category cannot be empty")
    private String category;

    @NotBlank(message = "Query Priority cannot be empty")
    private String priority;
}
