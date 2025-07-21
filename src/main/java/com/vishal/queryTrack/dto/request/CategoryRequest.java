package com.vishal.queryTrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    private String name;

    @NotNull(message = "Category icon cannot be empty")
    private String icon;

    @NotBlank(message = "Category description cannot be empty")
    private String description;
}
