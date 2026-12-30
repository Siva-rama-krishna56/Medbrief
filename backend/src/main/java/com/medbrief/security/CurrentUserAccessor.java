package com.medbrief.security;

import com.medbrief.exception.AuthException;
import com.medbrief.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserAccessor {

    private final UserRepository userRepository;

    public CurrentUserAccessor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || auth.getPrincipal() == null || !(auth.getPrincipal() instanceof String)) {
            throw new AuthException("Authentication required");
        }
        String email = (String) auth.getPrincipal();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new AuthException("User not found"))
            .getId();
    }
}