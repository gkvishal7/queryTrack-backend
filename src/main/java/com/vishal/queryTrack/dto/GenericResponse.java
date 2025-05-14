package com.vishal.queryTrack.dto;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GenericResponse<T>
{
    private String message;
    private T data;
}
