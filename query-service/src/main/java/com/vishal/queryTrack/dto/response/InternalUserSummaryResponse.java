package com.vishal.queryTrack.dto.response;

import java.util.UUID;

import com.vishal.queryTrack.models.enums.Department;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalUserSummaryResponse {
    private UUID userId;
    private String username;
    private String emailId;
    private Department department;
}
