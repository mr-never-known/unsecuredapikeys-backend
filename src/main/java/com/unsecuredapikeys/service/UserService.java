package com.unsecuredapikeys.service;

import com.unsecuredapikeys.exception.UnauthorizedException;
import com.unsecuredapikeys.model.User;
import com.unsecuredapikeys.model.UserRole;
import com.unsecuredapikeys.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for managing users and their roles
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get or create a user
     */
    @Transactional
    public User getOrCreateUser(String email, UserRole role) {
        Optional<User> existing = userRepository.findByEmail(email);

        if (existing.isPresent()) {
            return existing.get();
        }

        User newUser = User.builder()
                .email(email)
                .role(role)
                .active(true)
                .build();

        User saved = userRepository.save(newUser);
        log.info("Created new user: {} with role: {}", email, role);
        return saved;
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmailAndActiveTrue(email);
    }

    /**
     * Promote a user to admin role
     */
    @Transactional
    public User promoteToAdmin(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));

        if (user.isAdmin()) {
            log.warn("User already admin: {}", email);
            return user;
        }

        user.setRole(UserRole.ADMIN);
        User updated = userRepository.save(user);
        log.info("Promoted user to admin: {}", email);
        return updated;
    }

    /**
     * Demote an admin user to viewer
     */
    @Transactional
    public User demoteToViewer(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));

        if (!user.isAdmin()) {
            log.warn("User is not admin: {}", email);
            return user;
        }

        user.setRole(UserRole.VIEWER);
        User updated = userRepository.save(user);
        log.info("Demoted user to viewer: {}", email);
        return updated;
    }

    /**
     * Check if user is admin
     */
    @Transactional(readOnly = true)
    public boolean isAdmin(String email) {
        return userRepository.findByEmailAndActiveTrue(email)
                .map(User::isAdmin)
                .orElse(false);
    }

    /**
     * Deactivate a user
     */
    @Transactional
    public User deactivateUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));

        user.setActive(false);
        User updated = userRepository.save(user);
        log.info("Deactivated user: {}", email);
        return updated;
    }
}
