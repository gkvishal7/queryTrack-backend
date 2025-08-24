package com.vishal.queryTrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class QueryRequest 
{
    @NotBlank(message = "Query title cannot be empty")
    private String title;

    @NotBlank(message = "Query description cannot be empty")
    private String description;

    private String status;

    @NotBlank(message = "Query CategoryName cannot be empty")
    private String categoryName;

    @NotBlank(message = "Query Priority cannot be empty")
    private String priority;
}
