package com.todo.todo_application.controller;


import com.todo.todo_application.dto.AuthResponse;
import com.todo.todo_application.dto.LoginRequest;
import com.todo.todo_application.dto.RegisterRequest;
import com.todo.todo_application.service.AuthService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Controller delegates business logic to the service.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        // HTTP 201 means a new resource was created.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }



    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        // Delegate authentication to the service layer.
        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

}