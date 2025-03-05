package com.vishal.queryTrack.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.UserRepo;

@Service
public class AuthService {
    private UserRepo userRepo;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthenticationManager authenticationManager;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager)
    {
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    private boolean isUserExist(String emailId)
    {
        Optional<User> user = userRepo.findByEmailId(emailId);
        if(user.isPresent())
            return true;
        
        return false;
    }

    public ResponseEntity<Map<String, Object>> login(LoginRequest request){
       try{
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails.getUsername());
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("emailId", userDetails.getUsername());
            response.put("roles", userDetails.getAuthorities());
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }catch(Exception ex){
            System.out.println("Exception: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("Error", "Invalid Credentials"));
        }

    }

    public ResponseEntity<Map<String, Object>> register(RegisterRequest request)
    {
        User user = new User();
        boolean isUserPresent = isUserExist(request.getEmailId());
        if(isUserPresent)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("Error", "User already exist"));
        
        user.setEmailId(request.getEmailId());
        user.setUsername(request.getUsername());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if(request.getEmailId().equals("admin@gmail.com"))
            user.setRole(UserRole.ADMIN);
        else
            user.setRole(UserRole.USER);

        userRepo.save(user);

        String token = jwtService.generateToken(user.getEmailId());
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("emailId", user.getEmailId());
        response.put("roles", user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public String logout(String token){
        return "Logout";
    }
    

}
