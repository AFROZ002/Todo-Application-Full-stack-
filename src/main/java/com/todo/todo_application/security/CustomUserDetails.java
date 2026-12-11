package com.todo.todo_application.security;
import com.todo.todo_application.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user;

    // Wraps our application entity for Spring Security.
    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        // Spring Security expects role authorities
        // in the format ROLE_USER or ROLE_ADMIN.
        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                )
        );
    }

    @Override
    public String getPassword() {
        // Returns the stored BCrypt hash, not raw password.
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        // We are using username as the login identifier.
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // Gives access to our application-specific user data.
    public User getUser() {
        return user;
    }
}
