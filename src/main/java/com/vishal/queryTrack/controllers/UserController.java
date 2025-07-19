package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.request.PasswordUpdateRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("")
    public ResponseEntity<GenericResponse<UserDetailsResponse>> getMyDetails(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        UUID userId = currentUser.getId();
        logger.info("Fetching details for user with ID: {}", userId);

        UserDetailsResponse userDetails = userService.getUserDetailsById(userId);

        GenericResponse<UserDetailsResponse> response = new GenericResponse<>("User details fetched successfully.", userDetails);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("")
    public ResponseEntity<GenericResponse<UserDetailsResponse>> updateMyDetails(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody UserDetailsRequest request) {

        UUID userId = currentUser.getId();
        logger.info("Updating details for user with ID: {}", userId);

        UserDetailsResponse updatedUserDetails = userService.updateUserDetails(userId, request);

        GenericResponse<UserDetailsResponse> response = new GenericResponse<>("User details updated successfully.", updatedUserDetails);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/password")
    public ResponseEntity<GenericResponse<String>> updateMyPassword(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody PasswordUpdateRequest request) {

        UUID userId = currentUser.getId();
        logger.info("Updating password for user with ID: {}", userId);

        userService.updatePassword(userId, request);

        GenericResponse<String> response = new GenericResponse<>("Password updated successfully.", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
