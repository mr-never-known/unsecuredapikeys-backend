package com.unsecuredapikeys.scanner;

/**
 * A lightweight record representing a secret detection pattern.
 * Used by the scanner for efficient regex matching.
 */
public record SecretPattern(
    String name,
    String secretType,
    String regex,
    String description
) {
    public java.util.regex.Pattern compiledRegex() {
        return java.util.regex.Pattern.compile(regex, java.util.regex.Pattern.CASE_INSENSITIVE);
    }
}
