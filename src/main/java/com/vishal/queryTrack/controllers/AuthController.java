package com.vishal.queryTrack.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login( @RequestBody LoginRequest request){
        return authService.login(request);
    }

    @PostMapping("/logout")
    public String logout(@RequestBody String entity) {
        return authService.logout(entity);
    }
    

}
