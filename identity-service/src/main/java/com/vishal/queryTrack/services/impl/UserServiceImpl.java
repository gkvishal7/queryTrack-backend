package com.vishal.queryTrack.services.impl;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.dto.request.PasswordUpdateRequest;
import com.vishal.queryTrack.dto.request.UserDetailsRequest;
import com.vishal.queryTrack.dto.response.UserDetailsResponse;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.mapper.UserMapper;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.UserService;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetailsResponse getUserDetailsById(UUID userId) {
        logger.info("Attempting to fetch user details for ID: {}", userId);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));
        return UserMapper.toUserDetailsResponse(user);
    }

    @Override
    public UserDetailsResponse updateUserDetails(UUID userId, UserDetailsRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));

        UserMapper.updateUserDetailsFromRequest(request, user);
        return UserMapper.toUserDetailsResponse(userRepo.save(user));
    }

    @Override
    public void updatePassword(UUID userId, PasswordUpdateRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new AuthException.InvalidCredentialsException("Current password does not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepo.save(user);
    }
}
