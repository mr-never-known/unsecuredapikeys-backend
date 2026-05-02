package com.unsecuredapikeys.util;

/**
 * Utility for masking and unmasking secrets
 * Masking strategy:
 * - For keys < 8 chars: show first character + asterisks
 * - For keys >= 8 chars: show first 4 + asterisks + last 4
 */
public class SecretMaskingUtil {

    /**
     * Mask a secret value
     */
    public static String maskSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            return secret;
        }

        if (secret.length() <= 4) {
            return "*".repeat(Math.max(0, secret.length() - 1)) + (secret.length() > 0 ? secret.charAt(0) : "");
        }

        if (secret.length() <= 8) {
            return secret.charAt(0) + "*".repeat(secret.length() - 2) + secret.charAt(secret.length() - 1);
        }

        // Show first 4 and last 4
        String first4 = secret.substring(0, 4);
        String last4 = secret.substring(secret.length() - 4);
        int hiddenLength = secret.length() - 8;

        return first4 + "*".repeat(hiddenLength) + last4;
    }

    /**
     * Check if a string is already masked (contains asterisks)
     */
    public static boolean isMasked(String value) {
        return value != null && value.contains("*");
    }
}
