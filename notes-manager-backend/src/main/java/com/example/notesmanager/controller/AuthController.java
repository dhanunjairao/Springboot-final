package com.example.notesmanager.controller;

import com.example.notesmanager.dto.AuthRequest;
import com.example.notesmanager.dto.AuthResponse;
import com.example.notesmanager.entity.User;
import com.example.notesmanager.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        User user = userService.registerUser(request);
        return ResponseEntity.ok(new AuthResponse("User registered successfully", user.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        userService.authenticateUser(request);
        return ResponseEntity.ok(new AuthResponse("Login successful", request.getUsername()));
    }
}
