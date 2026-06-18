package com.vrbs.controller;

import com.vrbs.dto.ApiResponse;
import com.vrbs.dto.LoginRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    @PostMapping("/login")
    public ApiResponse login(@RequestBody LoginRequest request) {
        if (ADMIN_USERNAME.equals(request.getUsername()) && ADMIN_PASSWORD.equals(request.getPassword())) {
            return new ApiResponse(true, "Admin login successful", Map.of("role", "admin", "username", "admin"));
        }
        return new ApiResponse(false, "Invalid username or password");
    }
}
