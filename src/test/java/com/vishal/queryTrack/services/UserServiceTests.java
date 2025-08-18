package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.PasswordUpdateRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserDetailsRequest userDetailsRequest;
    private PasswordUpdateRequest passwordUpdateRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmailId("test@example.com");
        user.setPassword("encodedPassword");
        user.setQueries(new ArrayList<>());
        userDetailsRequest = new UserDetailsRequest("Test User", "test@example.com", "1234567890", Department.IT_SUPPORT);
        passwordUpdateRequest = new PasswordUpdateRequest("oldPassword", "newPassword");
    }

    @Test
    void getUserDetailsById_success() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        UserDetailsResponse result = userService.getUserDetailsById(user.getId());

        assertNotNull(result);
        assertEquals(user.getEmailId(), result.getEmailId());
        verify(userRepo, times(1)).findById(user.getId());
    }

    @Test
    void updateUserDetails_success() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepo.save(any(User.class))).thenReturn(user);
        UserDetailsResponse result = userService.updateUserDetails(user.getId(), userDetailsRequest);

        assertNotNull(result);
        assertEquals(userDetailsRequest.getEmailId(), result.getEmailId());
        assertEquals(userDetailsRequest.getUsername(), result.getUsername());
        verify(userRepo, times(1)).findById(user.getId());
        verify(userRepo, times(1)).save(any(User.class));
    }

    @Test
    void updateUserDetails_throwsException_whenUserNotFound() {
        when(userRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userService.updateUserDetails(UUID.randomUUID(), userDetailsRequest));
        verify(userRepo, times(1)).findById(any(UUID.class));
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void updatePassword_success() {
        String initialPassword = user.getPassword();
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordUpdateRequest.getCurrentPassword(), initialPassword)).thenReturn(true);
        when(passwordEncoder.encode(passwordUpdateRequest.getNewPassword())).thenReturn("newEncodedPassword");
        when(userRepo.save(any(User.class))).thenReturn(user);

        userService.updatePassword(user.getId(), passwordUpdateRequest);

        verify(userRepo, times(1)).findById(user.getId());
        verify(passwordEncoder, times(1)).matches(passwordUpdateRequest.getCurrentPassword(), initialPassword);
        verify(passwordEncoder, times(1)).encode(passwordUpdateRequest.getNewPassword());
        verify(userRepo, times(1)).save(any(User.class));
        assertEquals("newEncodedPassword", user.getPassword());
    }

    @Test
    void updatePassword_throwsException_whenUserNotFound() {
        when(userRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userService.updatePassword(UUID.randomUUID(), passwordUpdateRequest));
        verify(userRepo, times(1)).findById(any(UUID.class));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void updatePassword_throwsException_whenCurrentPasswordMismatch() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordUpdateRequest.getCurrentPassword(), user.getPassword())).thenReturn(false);

        assertThrows(AuthException.InvalidCredentialsException.class, () -> userService.updatePassword(user.getId(), passwordUpdateRequest));
        verify(userRepo, times(1)).findById(user.getId());
        verify(passwordEncoder, times(1)).matches(passwordUpdateRequest.getCurrentPassword(), user.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepo, never()).save(any(User.class));
    }

}