package com.todo.todo_application.dto;

// Response contains public user information only.
// Never expose the password or password hash.
public record AuthResponse(
        Long id,
        String name,
        String username,
        String email,
        String role,
        String message
) {
}