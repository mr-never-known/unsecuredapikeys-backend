package com.unsecuredapikeys.config;

import com.unsecuredapikeys.model.User;
import com.unsecuredapikeys.repository.UserRepository;
import com.unsecuredapikeys.util.AuthorizationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;

/**
 * Request interceptor to extract and set user role from headers
 * Expects header format: X-User-Email: admin@example.com
 * 
 * For development/admin purposes, can be extended with Bearer tokens
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;
    private static final String USER_EMAIL_HEADER = "X-User-Email";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            String userEmail = request.getHeader(USER_EMAIL_HEADER);

            if (userEmail != null && !userEmail.isBlank()) {
                Optional<User> userOpt = userRepository.findByEmailAndActiveTrue(userEmail);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    AuthorizationUtil.setCurrentUser(user);
                    log.debug("User authenticated: {} with role: {}", userEmail, user.getRole());
                }
            }
        } catch (Exception e) {
            log.warn("Error processing user authorization header: {}", e.getMessage());
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // Clean up context after request completes
        AuthorizationUtil.clearCurrentUser();
    }
}
