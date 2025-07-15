package com.vishal.queryTrack.dto;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    
    private String username;
    private String emailId;
    private Department department;
    private String phoneNumber;
    private String password;
    private UserRole role;
}
