package com.bishe.banksystem.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    
    @GetMapping("/")
    public String home() {
        return "Bank System API is running";
    }
    
    @GetMapping("/health")
    public String health() {
        return "Bank System API is healthy";
    }
}