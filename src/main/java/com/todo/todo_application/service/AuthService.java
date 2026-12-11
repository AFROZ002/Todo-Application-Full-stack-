package com.todo.todo_application.service;


import org.springframework.security.core.Authentication;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import com.todo.todo_application.dto.AuthResponse;
import com.todo.todo_application.dto.LoginRequest;
import com.todo.todo_application.dto.RegisterRequest;
import com.todo.todo_application.entity.User;
import com.todo.todo_application.entity.UserRole;
import com.todo.todo_application.repository.UserRepository;
import com.todo.todo_application.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import org.springframework.security.core.AuthenticationException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    // Constructor injection makes dependencies explicit
    // and allows easy unit testing with Mockito.
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Normalize input to avoid whitespace and
        // case-related duplicate account problems.
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        // Check duplicate username.
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        // Check duplicate email.
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        // Create a new user entity.
        User user = new User();

        user.setName(request.getName().trim());
        user.setUsername(username);
        user.setEmail(email);

        // Hash the raw password before saving.
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Never allow the client to decide its own role.
        user.setRole(UserRole.USER);

        // Persist user in MySQL.
        User savedUser = userRepository.save(user);

        // Return safe user information.
        return new AuthResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "Registration successful"
        );
    }



    public AuthResponse login(LoginRequest request) {

        try {

            // Create an unauthenticated authentication request.
            // At this point, Spring has not verified credentials.
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername().trim(),
                            request.getPassword()
                    );

            // Spring Security performs the actual authentication.
            Authentication authenticated =
                    authenticationManager.authenticate(authentication);

            // Retrieve the authenticated user principal.
            CustomUserDetails userDetails =
                    (CustomUserDetails) authenticated.getPrincipal();

            User user = userDetails.getUser();

            // Return safe user information.
            return new AuthResponse(
                    user.getId(),
                    user.getName(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole().name(),
                    "Login successful"
            );

        } catch (AuthenticationException ex) {

            // Don't reveal whether username or password was incorrect.
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }
    }

}
