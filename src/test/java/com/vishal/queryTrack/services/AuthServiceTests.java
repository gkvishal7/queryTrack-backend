package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.AuthResponse;
import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
public class AuthServiceTests
{
    @InjectMocks
    private  AuthService authService;

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenService refreshTokenService;


    User user = User.builder()
        .id(UUID.randomUUID())
        .username("user")
        .emailId("user@gmail.com")
        .phoneNumber("1234567890")
        .role(UserRole.USER)
        .build();

    UserDetails userDetails = org.springframework.security.core.userdetails.User
        .withUsername("user@gmail.com")
        .password("password@user")
        .authorities(Collections.emptyList())
        .build();

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setup()
    {
        loginRequest = new LoginRequest("user@gmail.com", "password@user");
        registerRequest = new RegisterRequest("user", "user@gmail.com", Department.ENGINEERING ,  "1234567890", "password@user");
    }


    @Test
    void login_success()
    {
        Authentication authentication = Mockito.mock(Authentication.class);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(authentication);
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        Mockito.when(userRepo.findByEmailId("user@gmail.com")).thenReturn(Optional.of(user));
        Mockito.when(jwtService.generateAccessToken(user.getEmailId(), user.getId())).thenReturn("access-token");
        Mockito.when(jwtService.generateRefreshToken(user.getEmailId(), user.getId())).thenReturn("refresh-token");

        RefreshToken savedRefreshToken = new RefreshToken();
        savedRefreshToken.setToken("refresh-token");

        Mockito.when(refreshTokenService.createRefreshToken(user, "refresh-token")).thenReturn(savedRefreshToken);

        GenericResponse<?> response = authService.login(loginRequest);

        assertNotNull(response.getData());
        AuthResponse authResponse = (AuthResponse) response.getData();
        assertEquals("access-token", authResponse.getAccessToken());
        assertEquals("refresh-token", authResponse.getRefreshToken());
        assertEquals("user@gmail.com", authResponse.getEmailId());

    }

    @Test
    void register_success()
    {
        Mockito.when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");

        Mockito.when(userRepo.save(Mockito.any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(UUID.randomUUID()); // simulate DB generated ID
            return u;
        });

        Mockito.when(jwtService.generateAccessToken(Mockito.eq(registerRequest.getEmailId()), Mockito.any(UUID.class))).thenReturn("access-token");
        Mockito.when(jwtService.generateRefreshToken(Mockito.eq(registerRequest.getEmailId()), Mockito.any(UUID.class))).thenReturn("refresh-token");

        RefreshToken savedRefreshToken = new RefreshToken();
        savedRefreshToken.setToken("refresh-token");

        Mockito.when(refreshTokenService.createRefreshToken(Mockito.any(User.class), Mockito.eq("refresh-token"))).thenReturn(savedRefreshToken);

        GenericResponse<?> response = authService.register(registerRequest);

        // Assert
        assertNotNull(response.getData());
        AuthResponse authResponse = (AuthResponse) response.getData();
        assertEquals("access-token", authResponse.getAccessToken());
        assertEquals("refresh-token", authResponse.getRefreshToken());
        assertEquals("user@gmail.com", authResponse.getEmailId());
        assertEquals("user", authResponse.getUsername());
        assertEquals("1234567890", authResponse.getPhoneNumber());
        assertEquals(UserRole.USER, authResponse.getRole());
    }

}
