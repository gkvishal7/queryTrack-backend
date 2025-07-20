package com.vishal.queryTrack.dto.response;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserDetailsResponse {


    private UUID id;

    @NotBlank( message = "Name cannot be blank")
    private String username;

    @NotBlank( message = "EmailId cannot be blank")
    private String emailId;

    @NotBlank( message = "Phone Number cannot be blank")
    private String phoneNumber;

    @NotBlank( message = "Department cannot be blank")
    private Department department;

    private UserRole role;

    private List<QueryResponse> queries;

}
