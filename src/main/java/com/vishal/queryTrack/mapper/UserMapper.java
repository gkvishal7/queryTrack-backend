package com.vishal.queryTrack.mapper;

import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.models.User;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserMapper {

    public static UserDetailsResponse toUserDetailsResponse(User user) {
        return UserDetailsResponse.builder()
                .username(user.getUsername())
                .emailId(user.getEmailId())
                .department(user.getDepartment())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }

    public static AuthResponse toAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .emailId(user.getEmailId())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();
    }

    public static User toUser(RegisterRequest request, PasswordEncoder passwordEncoder) {
        return User.builder()
                .username(request.getUsername())
                .emailId(request.getEmailId())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .role(request.getRole())
                .build();
    }

    public static void updateUserDetailsFromRequest(UserDetailsRequest request, User user) {
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getEmailId() != null) {
            user.setEmailId(request.getEmailId());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getDepartment() != null) {
            user.setDepartment(request.getDepartment());
        }
    }
}
