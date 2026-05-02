package com.unsecuredapikeys.scanner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * Core secret detection engine.
 * Applies regex patterns and Shannon entropy analysis to detect secrets in text content.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecretScanner {

    private final PatternLoader patternLoader;

    private static final double ENTROPY_THRESHOLD = 4.5;
    private static final String[] ENTROPY_KEYWORDS = {"key", "secret", "token", "password", "passwd", "credential", "api_key", "apikey"};

    /**
     * Scan a block of text content and return all detected secrets.
     */
    public List<ScanMatch> scan(String content, String filePath) {
        List<ScanMatch> matches = new ArrayList<>();
        List<SecretPattern> patterns = patternLoader.getEnabledPatterns();

        String[] lines = content.split("\n");

        for (int lineNum = 0; lineNum < lines.length; lineNum++) {
            String line = lines[lineNum];

            // Skip empty lines and comments
            if (line.isBlank() || line.trim().startsWith("//") || line.trim().startsWith("#")) {
                continue;
            }

            // Pattern-based detection
            for (SecretPattern pattern : patterns) {
                Matcher matcher = pattern.compiledRegex().matcher(line);
                while (matcher.find()) {
                    String matched = matcher.group();
                    matches.add(new ScanMatch(
                            pattern.secretType(),
                            pattern.name(),
                            matched,
                            maskSecret(matched),
                            filePath,
                            lineNum + 1,
                            calculateEntropy(matched)
                    ));
                }
            }

            // Entropy-based detection for generic high-entropy strings
            detectHighEntropyStrings(line, filePath, lineNum + 1, matches);
        }

        log.debug("Scanned file={} found {} matches", filePath, matches.size());
        return matches;
    }

    /**
     * Detect high-entropy strings near sensitive keywords.
     */
    private void detectHighEntropyStrings(String line, String filePath, int lineNumber, List<ScanMatch> matches) {
        String lowerLine = line.toLowerCase();
        boolean hasKeyword = false;
        for (String keyword : ENTROPY_KEYWORDS) {
            if (lowerLine.contains(keyword)) {
                hasKeyword = true;
                break;
            }
        }

        if (!hasKeyword) return;

        // Extract potential secret values (strings after = or : or in quotes)
        String[] tokens = line.split("[=:\"'\\s]+");
        for (String token : tokens) {
            if (token.length() >= 16 && token.length() <= 256) {
                double entropy = calculateEntropy(token);
                if (entropy > ENTROPY_THRESHOLD) {
                    // Check if this wasn't already matched by a pattern
                    boolean alreadyMatched = matches.stream()
                            .anyMatch(m -> m.filePath().equals(filePath) && m.lineNumber() == lineNumber);
                    if (!alreadyMatched) {
                        matches.add(new ScanMatch(
                                "High-Entropy String",
                                "entropy_detection",
                                token,
                                maskSecret(token),
                                filePath,
                                lineNumber,
                                entropy
                        ));
                    }
                }
            }
        }
    }

    /**
     * Calculate Shannon entropy of a string.
     * Higher entropy = more random = more likely to be a secret.
     */
    public static double calculateEntropy(String input) {
        if (input == null || input.isEmpty()) return 0.0;

        int[] freq = new int[256];
        for (char c : input.toCharArray()) {
            freq[c]++;
        }

        double entropy = 0.0;
        double len = input.length();
        for (int f : freq) {
            if (f > 0) {
                double p = f / len;
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }
        return Math.round(entropy * 100.0) / 100.0;
    }

    /**
     * Mask a secret value for safe storage.
     * Shows first 4 and last 4 characters, masks the middle.
     */
    public static String maskSecret(String secret) {
        if (secret == null || secret.length() <= 8) {
            return "****";
        }
        return secret.substring(0, 4) + "****" + secret.substring(secret.length() - 4);
    }

    /**
     * Immutable record for a scan match result.
     */
    public record ScanMatch(
            String secretType,
            String patternName,
            String unmaskedValue,
            String maskedValue,
            String filePath,
            int lineNumber,
            double entropy
    ) {}
}
