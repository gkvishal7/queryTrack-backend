package com.vishal.queryTrack.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/")
public class HomeController {
    
    @GetMapping("/")
    public String home() {
        System.out.println("Hello World");
        return "Hello World";
    }
}
