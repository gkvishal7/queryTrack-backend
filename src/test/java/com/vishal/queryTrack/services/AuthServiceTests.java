package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.services.impl.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthServiceTests
{
    @InjectMocks
    private AuthServiceImpl authenticationServiceImpl;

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

    private User user;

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

        user = User.builder()
                .id(UUID.randomUUID())
                .username("user")
                .emailId("user@gmail.com")
                .phoneNumber("1234567890")
                .role(UserRole.USER)
                .password("encodedPassword")
                .build();
    }


    @Test
    void login_success()
    {
        Authentication authentication = Mockito.mock(Authentication.class);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(authentication);
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        Mockito.when(userRepo.findByEmailId("user@gmail.com")).thenReturn(Optional.of(user));
        Mockito.when(jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name())).thenReturn("access-token");
        Mockito.when(jwtService.generateRefreshToken(user.getEmailId(), user.getId(), user.getRole().name())).thenReturn("refresh-token");

        RefreshToken savedRefreshToken = new RefreshToken();
        savedRefreshToken.setToken("refresh-token");

        Mockito.when(refreshTokenService.createRefreshToken(user, "refresh-token")).thenReturn(savedRefreshToken);

        AuthResponse authResponse = authenticationServiceImpl.login(loginRequest);

        assertNotNull(authResponse);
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
            u.setId(UUID.randomUUID());
            return u;
        });

        Mockito.when(jwtService.generateAccessToken(Mockito.eq(registerRequest.getEmailId()), Mockito.any(UUID.class), Mockito.eq(UserRole.USER.toString()))).thenReturn("access-token");
        Mockito.when(jwtService.generateRefreshToken(Mockito.eq(registerRequest.getEmailId()), Mockito.any(UUID.class), Mockito.eq(UserRole.USER.toString()))).thenReturn("refresh-token");

        RefreshToken savedRefreshToken = new RefreshToken();
        savedRefreshToken.setToken("refresh-token");

        Mockito.when(refreshTokenService.createRefreshToken(Mockito.any(User.class), Mockito.eq("refresh-token"))).thenReturn(savedRefreshToken);

        AuthResponse authResponse = authenticationServiceImpl.register(registerRequest);

        // Assert
        assertNotNull(authResponse);
        assertEquals("access-token", authResponse.getAccessToken());
        assertEquals("refresh-token", authResponse.getRefreshToken());
        assertEquals("user@gmail.com", authResponse.getEmailId());
        assertEquals("user", authResponse.getUsername());
        assertEquals("1234567890", authResponse.getPhoneNumber());
        assertEquals(UserRole.USER, authResponse.getRole());
    }

    @Test
    void register_userAlreadyExists() {
        Mockito.when(userRepo.findByEmailId(Mockito.anyString())).thenReturn(Optional.of(user));

        AuthException.UserAlreadyExistsException thrown = assertThrows(AuthException.UserAlreadyExistsException.class, () -> {
            authenticationServiceImpl.register(registerRequest);
        });

        assertEquals("User with this email already exists", thrown.getMessage());
    }

    @Test
    void login_userNotFoundAfterAuthentication() {
        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(authentication);
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        Mockito.when(userRepo.findByEmailId(Mockito.anyString())).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            authenticationServiceImpl.login(loginRequest);
        });

        assertEquals("User not found after authentication", thrown.getMessage());
    }

    @Test
    void logout_success() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("validRefreshToken");

        Mockito.doNothing().when(refreshTokenService).deleteRefreshToken(Mockito.anyString());

        String response = authenticationServiceImpl.logout(refreshToken.getToken());

        assertEquals("Logout successful", response);
        Mockito.verify(refreshTokenService, Mockito.times(1)).deleteRefreshToken(Mockito.anyString());
    }

    @Test
    void refresh_invalidToken() {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("invalidRefreshToken");

        Mockito.when(refreshTokenService.fetchRefreshToken(Mockito.anyString()))
            .thenThrow(new AuthException.InvalidRefreshTokenException("Refresh token not found"));

        AuthException.InvalidRefreshTokenException thrown = assertThrows(AuthException.InvalidRefreshTokenException.class, () -> {
            authenticationServiceImpl.refresh(refreshToken);
        });

        assertEquals("Refresh token not found", thrown.getMessage());
    }

    @Test
    void refresh_expiredToken() {
        RefreshToken expiredRefreshToken = new RefreshToken();
        expiredRefreshToken.setToken("expiredRefreshToken");
        expiredRefreshToken.setExpiryDate(java.time.Instant.now().minusSeconds(100)); // Set to a past date
        expiredRefreshToken.setUser(user);

        Mockito.when(refreshTokenService.fetchRefreshToken(Mockito.anyString()))
            .thenReturn(expiredRefreshToken);
        Mockito.when(refreshTokenService.isValidRefreshToken(Mockito.anyString()))
            .thenReturn(false);

        AuthException.InvalidRefreshTokenException thrown = assertThrows(AuthException.InvalidRefreshTokenException.class, () -> {
            authenticationServiceImpl.refresh(expiredRefreshToken);
        });

        assertEquals("Invalid refresh token", thrown.getMessage());
    }

    @Test
    void deleteUser_success() {
        Mockito.when(userRepo.findById(Mockito.any(UUID.class))).thenReturn(Optional.of(user));
        Mockito.doNothing().when(userRepo).delete(Mockito.any(User.class));

        String result = authenticationServiceImpl.deleteUser(UUID.randomUUID());

        assertEquals("User deleted successfully", result);
        Mockito.verify(userRepo, Mockito.times(1)).delete(Mockito.any(User.class));
    }

    @Test
    void deleteUser_userNotFound() {
        Mockito.when(userRepo.findById(Mockito.any(UUID.class))).thenReturn(Optional.empty());

        AuthException.UserNotFoundException thrown = assertThrows(AuthException.UserNotFoundException.class, () -> {
            authenticationServiceImpl.deleteUser(UUID.randomUUID());
        });

        assertEquals("User not found", thrown.getMessage());
    }

    
}