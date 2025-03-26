package com.vishal.queryTrack.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.services.AuthService;


@RestController
@RequestMapping("/api/public")
public class AuthController {
    
    private AuthService authService;

    public AuthController(AuthService service)
    {
        this.authService = service;
    }
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request)
    {
        Map<String, Object> response = authService.register(request);

        if (response.containsKey("Message")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login( @RequestBody LoginRequest request)
    {
        Map<String, Object> response = authService.login(request);

        if (response.containsKey("Message")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@RequestBody String refreshToken) 
    {
        
        if(refreshToken == null || refreshToken.isEmpty())
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("Message", "Refresh token is required"));
            
        Map<String, Object> response =  authService.logout(refreshToken);

        if (response.containsKey("Message")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);   
        }
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody Map<String, String> request) 
    {
        Map<String, Object> response = authService.refresh(request.get("refreshToken"));

        if (response.containsKey("Error")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    

}
