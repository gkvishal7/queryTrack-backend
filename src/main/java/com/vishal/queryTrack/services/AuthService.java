package com.vishal.queryTrack.services;

import java.util.Optional;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.AuthResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.UserRepo;

@Service
public class AuthService {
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
        Optional<User> user = userRepo.findByEmailId(emailId);
        if(user.isPresent())
            return true;
        
        return false;
    }

    private boolean isPhoneNumberExist(String phoneNumber)
    {
        System.out.println(phoneNumber);
        Optional<User> user = userRepo.findByPhoneNumber(phoneNumber);
        if(user.isPresent())
            return true;
        
        return false;
    }

    public GenericResponse<?> login(LoginRequest request) {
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

        return GenericResponse.builder()
            .data(response)
            .build();
    }

    public GenericResponse<?> register(RegisterRequest request) {
        boolean isUserPresent = isUserExist(request.getEmailId());
        if (isUserPresent) {
            throw new IllegalArgumentException("User with this Email already exists");
        }
        
        boolean isPhoneNumberPresent = isPhoneNumberExist(request.getPhoneNumber());
        if (isPhoneNumberPresent) {
            throw new IllegalArgumentException("Please Enter a different Phone Number");
        }
        
        User user = User.builder()
            .emailId(request.getEmailId())
            .username(request.getUsername())
            .phoneNumber(request.getPhoneNumber())
            .password(passwordEncoder.encode(request.getPassword()))
            .build();

        if (request.getEmailId().equals("admin@gmail.com")) {
            user.setRole(UserRole.ADMIN);
        } else {
            user.setRole(UserRole.USER);
        }

        userRepo.save(user);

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

        return GenericResponse.builder()
            .data(response)
            .build();
    }

    public GenericResponse<?> logout(RefreshToken refreshToken){
        refreshTokenService.deleteRefreshToken(refreshToken.getToken());
        return GenericResponse.builder()
            .message("Logged Out Successfully")
            .build();
    }

    public GenericResponse<?> refresh(RefreshToken refreshToken)
    {
            RefreshToken storedToken = refreshTokenService.fetchRefreshToken(refreshToken.getToken());
        
            String accessToken = jwtService.generateAccessToken(storedToken.getUser().getEmailId(), storedToken.getUser().getId());
            AuthResponse authResponse = AuthResponse.builder().accessToken(accessToken).build();

            return GenericResponse.builder().data(authResponse).build();
    }

    public String deleteUser(Long userId )
    {
        try{

           userRepo.deleteById(userId);
            return "Deleted Successfully";
        }catch(Exception e){
            return "Error Deleting";
        }

    }
    

}
