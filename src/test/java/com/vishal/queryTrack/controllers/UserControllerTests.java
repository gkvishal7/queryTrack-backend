package com.vishal.queryTrack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.queryTrack.dto.request.PasswordUpdateRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(UserController.class)
@Import(UserControllerTests.NoSecurityConfig.class)
@ActiveProfiles("test")
public class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDetailsRequest userDetailsRequest;
    private UserDetailsResponse userDetailsResponse;
    private PasswordUpdateRequest passwordUpdateRequest;
    private UserPrincipal currentUser;

    @TestConfiguration
    static class NoSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http.csrf(customizer -> customizer.disable())
                .authorizeHttpRequests( request -> request.anyRequest().permitAll());

            return http.build();
        }
    }

    @BeforeEach
    void setUp() {
        UUID userId = UUID.randomUUID();
        userDetailsRequest = new UserDetailsRequest("updatedUser", "updated@example.com","0987654321", Department.ENGINEERING );
        userDetailsResponse = new UserDetailsResponse(userId, "updatedUser", "updated@example.com", "0987654321", Department.ENGINEERING, UserRole.USER, new QueryStats(5, 3, 2));
        passwordUpdateRequest = new PasswordUpdateRequest("oldPassword", "newPassword");
        User user = new User();
        user.setId(userId);
        user.setEmailId("user@example.com");
        user.setPassword("password");
        user.setRole(UserRole.USER);
        currentUser = new UserPrincipal(user);
    }

    @Test
    void getMyDetails_success() throws Exception {
        Mockito.when(userService.getUserDetailsById(Mockito.any(UUID.class)))
                .thenReturn(userDetailsResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/profile").with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User details fetched successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.emailId").value("updated@example.com"));
    }

    @Test
    void updateMyDetails_success() throws Exception {
        Mockito.when(userService.updateUserDetails(Mockito.eq(currentUser.getId()), Mockito.any(UserDetailsRequest.class)))
                .thenReturn(userDetailsResponse);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDetailsRequest))
                        .with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User details updated successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.emailId").value("updated@example.com"));
    }

    @Test
    void updateMyPassword_success() throws Exception {
        Mockito.doNothing().when(userService).updatePassword(Mockito.eq(currentUser.getId()), Mockito.any(PasswordUpdateRequest.class));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/profile/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordUpdateRequest))
                        .with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Password updated successfully."));
    }
}