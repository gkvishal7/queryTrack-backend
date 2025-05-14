package com.vishal.queryTrack.controllers;

import java.util.Map;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.models.RefreshToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<GenericResponse<?>> register(@RequestBody RegisterRequest request)
    {
        GenericResponse<?> response = authService.register(request);

        if (response.getMessage() != null && response.getData() == null ) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<GenericResponse<?>> login( @RequestBody LoginRequest request)
    {
        GenericResponse<?> response = authService.login(request);

        if (response.getMessage() != null && response.getData() == null ) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<GenericResponse<?>> logout(@RequestBody RefreshToken refreshToken)
    {
        
        if(refreshToken.getToken() == null || refreshToken.getToken().isEmpty())
        {
            GenericResponse<?> response = GenericResponse.builder().message("Refresh Token is required").build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        GenericResponse<?> response =  authService.logout(refreshToken);

        if (response.getMessage() != null && response.getData() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);   
        }
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/refresh")
    public ResponseEntity<GenericResponse<?>> refresh(@RequestBody RefreshToken refreshToken)
    {
        GenericResponse<?> response = authService.refresh(refreshToken);

        if (response.getMessage() != null && response.getData() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/deleteUser")
    public ResponseEntity<String> deleteUser(@RequestBody Map<String, Long> userId)
    {
        System.out.println(userId);
        Long id = userId.get("userId");
        String response = authService.deleteUser(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    

}
