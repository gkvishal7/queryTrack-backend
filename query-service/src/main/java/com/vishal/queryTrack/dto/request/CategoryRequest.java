package com.vishal.queryTrack.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "Category name cannot be empty")
    @JsonAlias("name")
    private String categoryName;

    @NotBlank(message = "Category icon cannot be empty")
    @JsonAlias("icon")
    private String categoryIcon;

    @NotBlank(message = "Category description cannot be empty")
    @JsonAlias("description")
    private String categoryDescription;
}
