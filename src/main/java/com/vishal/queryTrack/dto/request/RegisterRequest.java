package com.vishal.queryTrack.dto.request;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;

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
public class RegisterRequest {
    
    private String username;
    private String emailId;
    private Department department;
    private String phoneNumber;
    private String password;
    private UserRole role;
}
