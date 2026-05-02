package com.unsecuredapikeys.util;

import com.unsecuredapikeys.model.User;
import com.unsecuredapikeys.model.UserRole;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Utility class for handling user context and role information
 * Uses request attributes to store current user information
 */
public class AuthorizationUtil {

    private static final String USER_ATTRIBUTE = "current_user";
    private static final String USER_ROLE_ATTRIBUTE = "current_user_role";

    /**
     * Set the current user in request context
     */
    public static void setCurrentUser(User user) {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            request.setAttribute(USER_ATTRIBUTE, user);
            request.setAttribute(USER_ROLE_ATTRIBUTE, user.getRole());
        }
    }

    /**
     * Get the current user from request context
     */
    public static User getCurrentUser() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            Object user = request.getAttribute(USER_ATTRIBUTE);
            if (user instanceof User) {
                return (User) user;
            }
        }
        return null;
    }

    /**
     * Get current user's role
     */
    public static UserRole getCurrentUserRole() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            Object role = request.getAttribute(USER_ROLE_ATTRIBUTE);
            if (role instanceof UserRole) {
                return (UserRole) role;
            }
        }
        return UserRole.VIEWER; // Default to VIEWER if no role found
    }

    /**
     * Check if current user is admin
     */
    public static boolean isCurrentUserAdmin() {
        return getCurrentUserRole() == UserRole.ADMIN;
    }

    /**
     * Check if current user is authenticated
     */
    public static boolean isCurrentUserAuthenticated() {
        return getCurrentUser() != null;
    }

    /**
     * Set current user role (for testing/special cases)
     */
    public static void setCurrentUserRole(UserRole role) {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            request.setAttribute(USER_ROLE_ATTRIBUTE, role);
        }
    }

    /**
     * Get the current HTTP request
     */
    private static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest();
        }
        return null;
    }

    /**
     * Clear user context
     */
    public static void clearCurrentUser() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            request.removeAttribute(USER_ATTRIBUTE);
            request.removeAttribute(USER_ROLE_ATTRIBUTE);
        }
    }
}
