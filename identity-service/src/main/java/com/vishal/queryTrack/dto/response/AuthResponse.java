package com.vishal.queryTrack.dto.response;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class AuthResponse
{
    private String accessToken;
    private String refreshToken;
    private String emailId;
    private String username;
    private Department department;
    private String phoneNumber;
    private UserRole role;

}
