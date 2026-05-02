package com.unsecuredapikeys.scanner;

import java.util.regex.Pattern;

/**
 * Immutable record representing a compiled secret detection pattern.
 */
public record SecretPattern(
        String name,
        String secretType,
        Pattern compiledRegex,
        String rawRegex,
        String description
) {
    public SecretPattern(String name, String secretType, String regex, String description) {
        this(name, secretType, Pattern.compile(regex), regex, description);
    }
}
