package com.vishal.queryTrack.dto;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T>
{
    private String message;
    private T data;
}
