package com.vishal.queryTrack.services;

import java.util.Optional;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.AuthResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.exceptions.AuthException.UserAlreadyExistsException;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.UserRepo;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private UserRepo userRepo;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthenticationManager authenticationManager;
    private RefreshTokenService refreshTokenService;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService)
    {
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
    }

    private boolean isUserExist(String emailId)
    {
        logger.debug("Checking if user exists with email: {}", emailId);
        Optional<User> user = userRepo.findByEmailId(emailId);
        boolean exists = user.isPresent();
        logger.debug("User exists with email {}: {}", emailId, exists);
        return exists;
    }

    private boolean isPhoneNumberExist(String phoneNumber)
    {
        logger.debug("Checking if user exists with phone number: {}", phoneNumber);
        Optional<User> user = userRepo.findByPhoneNumber(phoneNumber);
        boolean exists = user.isPresent();
        logger.debug("User exists with phone number {}: {}", phoneNumber, exists);
        return exists;
    }

    public GenericResponse<?> login(LoginRequest request) {
        logger.info("Processing login for email: {}", request.getEmailId());
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepo.findByEmailId(userDetails.getUsername()).get();            

        String accessToken = jwtService.generateAccessToken(userDetails.getUsername(), user.getId());
        String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername(), user.getId());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        AuthResponse response = AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(savedRefreshToken.getToken())
            .emailId(user.getEmailId())
            .username(user.getUsername())
            .phoneNumber(user.getPhoneNumber())
            .role(user.getRole())
            .build();

        logger.info("Login successful for user: {} with role: {}", user.getEmailId(), user.getRole());
        return GenericResponse.builder()
            .data(response)
            .build();
    }

    public GenericResponse<?> register(RegisterRequest request) {
        logger.info("Processing registration for email: {}", request.getEmailId());
        boolean isUserPresent = isUserExist(request.getEmailId());
        if (isUserPresent) {
            logger.warn("Registration failed: User with email {} already exists", request.getEmailId());
            throw new UserAlreadyExistsException("User with this Email already exists");
        }
        
        boolean isPhoneNumberPresent = isPhoneNumberExist(request.getPhoneNumber());
        if (isPhoneNumberPresent) {
            logger.warn("Registration failed: Phone number {} already exists", request.getPhoneNumber());
            throw new UserAlreadyExistsException("Please Enter a different Phone Number");
        }
        
        User user = User.builder()
            .emailId(request.getEmailId())
            .username(request.getUsername())
            .phoneNumber(request.getPhoneNumber())
            .department(request.getDepartment())
            .password(passwordEncoder.encode(request.getPassword()))
            .build();

        if (request.getEmailId().equals("admin@gmail.com")) {
            user.setRole(UserRole.ADMIN);
        } else {
            user.setRole(UserRole.USER);
        }

        userRepo.save(user);
        logger.debug("User saved to database with ID: {}", user.getId());

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        AuthResponse response = AuthResponse.builder()
                                        .accessToken(accessToken)
                                        .refreshToken(savedRefreshToken.getToken())
                                        .emailId(user.getEmailId())
                                        .username(user.getUsername())
                                        .phoneNumber(user.getPhoneNumber())
                                        .role(user.getRole())
                                        .build();

        logger.info("Registration successful for user: {} with role: {}", user.getEmailId(), user.getRole());
        return GenericResponse.builder()
            .data(response)
            .build();
    }

    public GenericResponse<?> logout(RefreshToken refreshToken){
        logger.info("Processing logout for refresh token");
        refreshTokenService.deleteRefreshToken(refreshToken.getToken());
        logger.info("Logout successful - refresh token deleted");
        return GenericResponse.builder()
            .message("Logged Out Successfully")
            .build();
    }

    public GenericResponse<?> refresh(RefreshToken refreshToken)
    {
        logger.info("Processing token refresh");
        RefreshToken storedToken = refreshTokenService.fetchRefreshToken(refreshToken.getToken());
        
        String accessToken = jwtService.generateAccessToken(storedToken.getUser().getEmailId(), storedToken.getUser().getId());
        AuthResponse authResponse = AuthResponse.builder().accessToken(accessToken).build();

        logger.info("Token refresh successful for user: {}", storedToken.getUser().getEmailId());
        return GenericResponse.builder().data(authResponse).build();
    }

    public String deleteUser(Long userId )
    {
        logger.info("Attempting to delete user with ID: {}", userId);
        try{
            userRepo.deleteById(userId);
           logger.info("User deleted successfully with ID: {}", userId);
            return "Deleted Successfully";
        }catch(Exception e){
            logger.error("Error deleting user with ID {}: {}", userId, e.getMessage(), e);
            return "Error Deleting";
        }
    }
    

}
