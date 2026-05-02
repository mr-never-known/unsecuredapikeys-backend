package com.unsecuredapikeys.model;

/**
 * User roles in the application
 * VIEWER: Can see masked findings only
 * ADMIN: Can see unmasked findings and trigger auto scans
 */
public enum UserRole {
    VIEWER,
    ADMIN
}
