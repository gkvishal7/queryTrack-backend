package com.vishal.queryTrack.dto.response;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminUserSummaryResponse {
    private UUID id;
    private String username;
    private String emailId;
    private UserRole role;
    private Department department;
    private String phoneNumber;
    private long numberOfQueries;
}
