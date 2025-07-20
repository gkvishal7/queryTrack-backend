package com.vishal.queryTrack.mapper;

import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;

import org.springframework.security.crypto.password.PasswordEncoder;

public class UserMapper {

    public static UserDetailsResponse toUserDetailsResponse(User user) {
        return UserDetailsResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .emailId(user.getEmailId())
                .department(user.getDepartment())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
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
        if(request.getEmailId().equals("admin@gmail.com")){
            return User.builder()
                .username(request.getUsername())
                .emailId(request.getEmailId())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .role(UserRole.ADMIN)
                .build();
        }

        return User.builder()
                .username(request.getUsername())
                .emailId(request.getEmailId())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .role(UserRole.USER)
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

    public static AdminUserSummaryResponse toAdminUserSummaryResponse(User user, long numberOfQueries) {
        return AdminUserSummaryResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .emailId(user.getEmailId())
                .role(user.getRole())
                .department(user.getDepartment())
                .phoneNumber(user.getPhoneNumber())
                .numberOfQueries(numberOfQueries)
                .build();
    }
}
