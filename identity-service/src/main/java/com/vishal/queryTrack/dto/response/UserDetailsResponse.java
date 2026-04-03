package com.vishal.queryTrack.dto.response;

import java.util.UUID;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserDetailsResponse {
    private UUID id;
    private String username;
    private String emailId;
    private String phoneNumber;
    private Department department;
    private UserRole role;
}
