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
public class UserDetailsRequest {
    @NotBlank(message = "Username cannot be empty when updating profile")
    private String username;

    @NotBlank(message = "EmailId cannot be empty when updating profile")
    private String emailId;

    @NotBlank(message = "Phone Number cannot be empty when updating profile")
    private String phoneNumber;

    @NotNull(message = "Department cannot be empty")
    private Department department;
}
