package com.security.platform.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class CryptoUtils {

    private static final BCryptPasswordEncoder BCRYPT_ENCODER = new BCryptPasswordEncoder(12);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String hashMD5(String input) {
        return hash(input, "MD5");
    }

    public String hashSHA1(String input) {
        return hash(input, "SHA-1");
    }

    public String hashSHA256(String input) {
        return hash(input, "SHA-256");
    }

    public String hashSHA512(String input) {
        return hash(input, "SHA-512");
    }

    public String hashBCrypt(String input) {
        return BCRYPT_ENCODER.encode(input);
    }

    public boolean verifyBCrypt(String rawPassword, String hashedPassword) {
        return BCRYPT_ENCODER.matches(rawPassword, hashedPassword);
    }

    private String hash(String input, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash algorithm not found: " + algorithm, e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Get SHA-1 hash prefix for HIBP k-anonymity model
     */
    public String getSHA1Prefix(String password) {
        return hashSHA1(password).toUpperCase().substring(0, 5);
    }

    /**
     * Get full SHA-1 hash suffix for HIBP k-anonymity model
     */
    public String getSHA1Suffix(String password) {
        return hashSHA1(password).toUpperCase().substring(5);
    }

    public String generateSalt() {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
}
