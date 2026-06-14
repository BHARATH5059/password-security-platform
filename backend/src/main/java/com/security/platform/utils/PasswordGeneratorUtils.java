package com.security.platform.utils;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PasswordGeneratorUtils {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generatePassword(int length, boolean uppercase, boolean lowercase,
                                    boolean digits, boolean symbols) {
        if (length < 8) length = 8;
        if (length > 128) length = 128;

        StringBuilder charset = new StringBuilder();
        List<Character> requiredChars = new ArrayList<>();

        if (uppercase) {
            charset.append(UPPERCASE);
            requiredChars.add(UPPERCASE.charAt(SECURE_RANDOM.nextInt(UPPERCASE.length())));
        }
        if (lowercase) {
            charset.append(LOWERCASE);
            requiredChars.add(LOWERCASE.charAt(SECURE_RANDOM.nextInt(LOWERCASE.length())));
        }
        if (digits) {
            charset.append(DIGITS);
            requiredChars.add(DIGITS.charAt(SECURE_RANDOM.nextInt(DIGITS.length())));
        }
        if (symbols) {
            charset.append(SYMBOLS);
            requiredChars.add(SYMBOLS.charAt(SECURE_RANDOM.nextInt(SYMBOLS.length())));
        }

        // Fallback: if nothing selected, use all
        if (charset.isEmpty()) {
            charset.append(UPPERCASE).append(LOWERCASE).append(DIGITS);
        }

        String charsetStr = charset.toString();
        List<Character> passwordChars = new ArrayList<>(requiredChars);

        // Fill the rest randomly
        for (int i = passwordChars.size(); i < length; i++) {
            passwordChars.add(charsetStr.charAt(SECURE_RANDOM.nextInt(charsetStr.length())));
        }

        // Shuffle for uniform randomness
        Collections.shuffle(passwordChars, SECURE_RANDOM);

        StringBuilder password = new StringBuilder();
        for (Character c : passwordChars) {
            password.append(c);
        }
        return password.toString();
    }

    public List<String> generatePasswords(int count, int length, boolean uppercase,
                                           boolean lowercase, boolean digits, boolean symbols) {
        List<String> passwords = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            passwords.add(generatePassword(length, uppercase, lowercase, digits, symbols));
        }
        return passwords;
    }
}
