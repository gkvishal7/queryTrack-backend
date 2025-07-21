package com.vishal.queryTrack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.services.AuthService;
import com.vishal.queryTrack.services.JwtService;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.models.RefreshToken;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;

@WebMvcTest(controllers = AuthController.class, excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class})
@Import(AuthControllerTests.NoSecurityConfig.class)
@ActiveProfiles("test")
public class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    private final AuthResponse authResponse = AuthResponse.builder()
        .accessToken("accessToken")
        .refreshToken("refreshToken")
        .emailId("user@gmail.com")
        .username("user")
        .department(Department.SALES)
        .phoneNumber("1234567890")
        .role(UserRole.USER)
        .build();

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
    void setup() {
        loginRequest = new LoginRequest("user@gmail.com", "password@user");
        registerRequest = new RegisterRequest("user", "user@gmail.com", Department.ENGINEERING ,  "1234567890", "password@user");
    }

    @Test
    void registerTest_success() throws Exception {

        String jsonRegisterRequest = objectMapper.writeValueAsString(registerRequest);

        Mockito.when(authService.register(Mockito.any(RegisterRequest.class)))
            .thenReturn(authResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/register").content(jsonRegisterRequest).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User registered successfully"))
            .andExpect(MockMvcResultMatchers.status().isCreated())
            .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.emailId").value("user@gmail.com"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.phoneNumber").value("1234567890"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("USER"));
    }

    @Test
    void loginTest_Success() throws  Exception
    {
        String jsonLoginRequest = objectMapper.writeValueAsString(loginRequest);

        Mockito.when(authService.login(Mockito.any(LoginRequest.class)))
            .thenReturn(authResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/login").content(jsonLoginRequest).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Login successful"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.emailId").value("user@gmail.com"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.phoneNumber").value("1234567890"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("USER"));
    }

    @Test
    void loginTest_failure() throws  Exception
    {
        String jsonLoginRequest = objectMapper.writeValueAsString(loginRequest);

        Mockito.when(authService.login(Mockito.any(LoginRequest.class)))
            .thenThrow( new BadCredentialsException("Invalid Credentials"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/login").content(jsonLoginRequest).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isUnauthorized())
            .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Invalid Credentials"));
    }

    @Test
    void registerTest_userAlreadyExists() throws Exception {
        String jsonRegisterRequest = objectMapper.writeValueAsString(registerRequest);

        Mockito.when(authService.register(Mockito.any(RegisterRequest.class)))
            .thenThrow(new AuthException.UserAlreadyExistsException("User with this email already exists"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/register").content(jsonRegisterRequest).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isConflict())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User with this email already exists"));
    }

    @Test
    void logoutTest_success() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("validRefreshToken");

        Mockito.when(authService.logout(Mockito.any(RefreshToken.class)))
            .thenReturn("Logout successful");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/logout").content(objectMapper.writeValueAsString(refreshToken)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Logout successful"));
    }

    @Test
    void logoutTest_emptyToken() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("");

        Mockito.when(authService.logout(Mockito.any(RefreshToken.class)))
            .thenThrow(new AuthException.InvalidRefreshTokenException("Refresh token is required"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/logout").content(objectMapper.writeValueAsString(refreshToken)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isBadRequest())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Refresh token is required"));
    }

    @Test
    void refreshTest_success() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("validRefreshToken");

        Mockito.when(authService.refresh(Mockito.any(RefreshToken.class)))
            .thenReturn(authResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/refresh").content(objectMapper.writeValueAsString(refreshToken)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isCreated())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Token refreshed successfully"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.accessToken").value("accessToken"));
    }

    @Test
    void refreshTest_invalidToken() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("invalidRefreshToken");

        Mockito.when(authService.refresh(Mockito.any(RefreshToken.class)))
            .thenThrow(new AuthException.InvalidRefreshTokenException("Invalid refresh token"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/public/refresh").content(objectMapper.writeValueAsString(refreshToken)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isBadRequest())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void deleteUserTest_success() throws Exception {
        Map<String, UUID> userIdMap = Map.of("userId", UUID.randomUUID());

        Mockito.when(authService.deleteUser(Mockito.any(UUID.class)))
            .thenReturn("User deleted successfully");
            
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/public/deleteUser").content(objectMapper.writeValueAsString(userIdMap)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User deleted successfully"));
    }

    @Test
    void deleteUserTest_unauthorized() throws Exception {
        Map<String, UUID> userIdMap = Map.of("userId", UUID.randomUUID());

        Mockito.when(authService.deleteUser(Mockito.any(UUID.class)))
            .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to delete this user"));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/public/deleteUser").content(objectMapper.writeValueAsString(userIdMap)).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(MockMvcResultMatchers.status().isForbidden())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("You are not authorized to delete this user"));
    }
}