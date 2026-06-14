package com.security.platform.utils;

import org.springframework.stereotype.Component;

@Component
public class InputSanitizer {

    private static final int MAX_PASSWORD_LENGTH = 1000;
    private static final int MAX_TEXT_LENGTH = 500;

    /**
     * Sanitize password input — strips null bytes and control chars.
     * Does NOT strip special chars since those are valid in passwords.
     */
    public String sanitizePassword(String input) {
        if (input == null) return null;
        if (input.length() > MAX_PASSWORD_LENGTH) {
            input = input.substring(0, MAX_PASSWORD_LENGTH);
        }
        // Remove null bytes and vertical tabs
        return input.replaceAll("[\u0000\u000B\u000C]", "");
    }

    /**
     * Sanitize general text input (for hash endpoint).
     */
    public String sanitizeText(String input) {
        if (input == null) return null;
        if (input.length() > MAX_TEXT_LENGTH) {
            input = input.substring(0, MAX_TEXT_LENGTH);
        }
        return input.replaceAll("[\u0000\u000B\u000C]", "");
    }

    /**
     * Basic check: reject obviously malicious patterns that shouldn't
     * appear in a password analysis request.
     */
    public boolean containsSQLInjectionPattern(String input) {
        if (input == null) return false;
        String lower = input.toLowerCase();
        // Very conservative check — flag only clear SQL injection attempts
        return lower.contains("'; drop") ||
               lower.contains("1=1--") ||
               lower.contains("or 1=1") ||
               lower.contains("union select") ||
               lower.contains("exec(") ||
               lower.contains("xp_cmdshell");
    }

    /**
     * Check if text contains script-injection attempts.
     */
    public boolean containsXSSPattern(String input) {
        if (input == null) return false;
        String lower = input.toLowerCase();
        return lower.contains("<script") ||
               lower.contains("javascript:") ||
               lower.contains("onerror=") ||
               lower.contains("onload=") ||
               lower.contains("eval(") ||
               lower.contains("document.cookie");
    }
}
