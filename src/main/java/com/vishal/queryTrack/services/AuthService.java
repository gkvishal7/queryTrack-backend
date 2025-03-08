package com.vishal.queryTrack.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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

    public Map<String, Object> login(LoginRequest request){
       try{
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepo.findByEmailId(userDetails.getUsername())
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            String accessToken = jwtService.generateAccessToken(userDetails.getUsername(), user.getId());
            String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername(), user.getId());

            RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            response.put("refreshToken", savedRefreshToken.getToken());
            response.put("emailId", user.getEmailId());

            return response;

        }catch(BadCredentialsException ex){
            return Map.of("Error", "Invalid Credentials");
        }

    }

    public Map<String, Object> register(RegisterRequest request)
    {
        User user = new User();
        boolean isUserPresent = isUserExist(request.getEmailId());
        if(isUserPresent)
            return Map.of("Error", "User already exist");
        
        user.setEmailId(request.getEmailId());
        user.setUsername(request.getUsername());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if(request.getEmailId().equals("admin@gmail.com"))
            user.setRole(UserRole.ADMIN);
        else
            user.setRole(UserRole.USER);

        userRepo.save(user);

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername(), user.getId());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", savedRefreshToken.getToken());
        response.put("emailId", user.getEmailId());

        return response;
    }

    public Map<String, Object> logout(String refreshToken){
         try {
            refreshTokenService.deleteRefreshToken(refreshToken);
        } catch (Exception e) {
            return Map.of("Error", "Invalid Refresh Token");
        }

        return Map.of("Success", "Logged Out Successfully");
    }

    public Map<String, Object> refresh(String refreshToken)
    {
        try{

            RefreshToken storedToken = refreshTokenService.fetchRefreshToken(refreshToken);
        
            String accessToken = jwtService.generateAccessToken(storedToken.getUser().getEmailId(), storedToken.getUser().getId());
        
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
    
            return response;
        }catch(Exception e){
            return Map.of("Error", "Invalid Refresh Token");
        }

    }
    

}
