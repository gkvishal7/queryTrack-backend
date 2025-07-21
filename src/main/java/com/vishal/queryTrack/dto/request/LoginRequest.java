package com.vishal.queryTrack.dto.request;

import jakarta.validation.constraints.*;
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
public class LoginRequest {
    
    @NotBlank(message = "EmailId Cannot be empty")
    private String emailId;

    @NotBlank(message = "Password cannot be empty")
    private String password;
}
