package com.vishal.queryTrack.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class PasswordUpdateRequest {
    @NotBlank(message = "Current Password cannot be Null")
    private String currentPassword;
    
    @NotBlank(message = "New Password cannot be Null")
    private String newPassword;
}
