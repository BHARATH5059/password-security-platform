package com.security.platform.service;

import com.security.platform.dto.PasswordDTOs.HashRequest;
import com.security.platform.dto.PasswordDTOs.HashResponse;
import com.security.platform.utils.CryptoUtils;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class HashingService {

    private final CryptoUtils cryptoUtils;

    public HashingService(CryptoUtils cryptoUtils) {
        this.cryptoUtils = cryptoUtils;
    }

    private static final Map<String, String> ALGORITHM_DESCRIPTIONS = Map.of(
        "MD5",     "MD5 (Message Digest 5) — 128-bit hash. Cryptographically broken; never use for passwords.",
        "SHA-1",   "SHA-1 (Secure Hash Algorithm 1) — 160-bit hash. Deprecated and collision-vulnerable.",
        "SHA-256", "SHA-256 — Part of SHA-2 family. 256-bit hash. Secure but needs salting for passwords.",
        "SHA-512", "SHA-512 — 512-bit hash. Stronger than SHA-256, still needs salting.",
        "BCrypt",  "BCrypt — Adaptive password hashing with built-in salt. Recommended for passwords."
    );

    public HashResponse hashText(HashRequest request) {
        List<String> algorithms = request.getAlgorithms();
        if (algorithms == null || algorithms.isEmpty()) {
            algorithms = List.of("MD5", "SHA-1", "SHA-256", "SHA-512", "BCrypt");
        }

        Map<String, String> hashes       = new LinkedHashMap<>();
        Map<String, String> descriptions = new LinkedHashMap<>();

        for (String algo : algorithms) {
            String hash = computeHash(request.getText(), algo);
            if (hash != null) {
                hashes.put(algo, hash);
                descriptions.put(algo, ALGORITHM_DESCRIPTIONS.getOrDefault(algo, "Custom algorithm"));
            }
        }

        return HashResponse.builder()
            .originalText(request.getText())
            .hashes(hashes)
            .descriptions(descriptions)
            .build();
    }

    private String computeHash(String text, String algorithm) {
        return switch (algorithm.toUpperCase()) {
            case "MD5"           -> cryptoUtils.hashMD5(text);
            case "SHA-1","SHA1"  -> cryptoUtils.hashSHA1(text);
            case "SHA-256","SHA256" -> cryptoUtils.hashSHA256(text);
            case "SHA-512","SHA512" -> cryptoUtils.hashSHA512(text);
            case "BCRYPT"        -> cryptoUtils.hashBCrypt(text);
            default -> null;
        };
    }
}
