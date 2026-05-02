package com.unsecuredapikeys.controller;

import com.unsecuredapikeys.exception.UnauthorizedException;
import com.unsecuredapikeys.model.User;
import com.unsecuredapikeys.model.dto.ApiResponse;
import com.unsecuredapikeys.model.dto.UserResponse;
import com.unsecuredapikeys.service.UserService;
import com.unsecuredapikeys.util.AuthorizationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Admin-only endpoints for managing users and application settings
 */
@RestController
@RequestMapping("${app.api.prefix}/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    /**
     * Get current user info
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        User user = AuthorizationUtil.getCurrentUser();
        if (user == null) {
            return ResponseEntity.ok(ApiResponse.ok(
                    UserResponse.builder()
                            .email("anonymous")
                            .role("VIEWER")
                            .isAdmin(false)
                            .build()
            ));
        }

        return ResponseEntity.ok(ApiResponse.ok(UserResponse.fromEntity(user)));
    }

    /**
     * Check if current user is admin
     */
    @GetMapping("/is-admin")
    public ResponseEntity<ApiResponse<Boolean>> isCurrentUserAdmin() {
        boolean isAdmin = AuthorizationUtil.isCurrentUserAdmin();
        return ResponseEntity.ok(ApiResponse.ok(isAdmin));
    }

    /**
     * Promote a user to admin (requires current user to be admin)
     */
    @PostMapping("/users/{email}/promote")
    public ResponseEntity<ApiResponse<UserResponse>> promoteToAdmin(@PathVariable String email) {
        // Verify current user is admin
        if (!AuthorizationUtil.isCurrentUserAdmin()) {
            throw new UnauthorizedException("Only admins can promote users");
        }

        User promoted = userService.promoteToAdmin(email);
        return ResponseEntity.ok(ApiResponse.ok(
                UserResponse.fromEntity(promoted),
                "User promoted to admin successfully"
        ));
    }

    /**
     * Demote an admin user to viewer (requires current user to be admin)
     */
    @PostMapping("/users/{email}/demote")
    public ResponseEntity<ApiResponse<UserResponse>> demoteToViewer(@PathVariable String email) {
        // Verify current user is admin
        if (!AuthorizationUtil.isCurrentUserAdmin()) {
            throw new UnauthorizedException("Only admins can demote users");
        }

        User demoted = userService.demoteToViewer(email);
        return ResponseEntity.ok(ApiResponse.ok(
                UserResponse.fromEntity(demoted),
                "User demoted to viewer successfully"
        ));
    }

    /**
     * Get user details (requires admin)
     */
    @GetMapping("/users/{email}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetails(@PathVariable String email) {
        if (!AuthorizationUtil.isCurrentUserAdmin()) {
            throw new UnauthorizedException("Only admins can view user details");
        }

        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found: " + email));

        return ResponseEntity.ok(ApiResponse.ok(UserResponse.fromEntity(user)));
    }
}
