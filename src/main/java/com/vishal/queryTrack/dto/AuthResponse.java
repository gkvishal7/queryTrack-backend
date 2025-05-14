package com.vishal.queryTrack.dto;

import com.vishal.queryTrack.models.enums.UserRole;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse
{
    private String accessToken;
    private String refreshToken;
    private String emailId;
    private String username;
    private String phoneNumber;
    private UserRole role;

}
