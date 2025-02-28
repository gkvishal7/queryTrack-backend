package com.vishal.queryTrack.models;

import com.vishal.queryTrack.models.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class User {
    
    private Long id;
    private String username;
    private String emailId;
    private String password;
    private String profileDetails;
    private String phoneNumber;
    private UserRole role;

}
