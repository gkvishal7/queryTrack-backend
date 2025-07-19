package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.PasswordUpdateRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;

import java.util.UUID;

public interface UserService {
    
    UserDetailsResponse getUserDetailsById(UUID userId);
    UserDetailsResponse updateUserDetails(UUID userId, UserDetailsRequest request);
    void updatePassword(UUID userId, PasswordUpdateRequest request);
}
