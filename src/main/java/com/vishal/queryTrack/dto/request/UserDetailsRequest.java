package com.vishal.queryTrack.dto.request;

import com.vishal.queryTrack.models.enums.Department;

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
    private String username;
    private String emailId;
    private String phoneNumber;
    private Department department;
}
