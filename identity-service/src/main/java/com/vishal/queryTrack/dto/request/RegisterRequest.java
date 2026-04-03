package com.vishal.queryTrack.dto.request;

import com.vishal.queryTrack.models.enums.Department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @NotBlank(message = "Username Cannot be Empty")
    private String username;

    @NotBlank(message = "EmailId Cannot be Empty")
    private String emailId;

    @NotNull(message = "Department Cannot be Empty")
    private Department department;

    @NotBlank(message = "PhoneNumber Cannot be Empty")
    private String phoneNumber;

    @NotBlank(message = "Password Cannot be Empty")
    private String password;
}
