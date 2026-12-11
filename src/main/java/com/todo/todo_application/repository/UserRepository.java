package com.todo.todo_application.repository;



import com.todo.todo_application.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    // Checks whether username already exists.
    boolean existsByUsername(String username);

    // Checks whether email already exists.
    boolean existsByEmail(String email);


    // Retrieves the complete user record by username.
    Optional<User> findByUsername(String username);
}