package com.vishal.queryTrack.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;


@RestController
@RequestMapping("/")
public class AuthController {
    
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest user){
        return "Register Controller";
    }

    @PostMapping("/login")
    public String login( @RequestBody LoginRequest user){
        return "Login Controller";
    }

    @PostMapping("/logout")
    public String postMethodName(@RequestBody String entity) {
        return "Logging out";
    }
    

}
