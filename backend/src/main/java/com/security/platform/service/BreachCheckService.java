package com.security.platform.service;

import com.security.platform.dto.PasswordDTOs.BreachResponse;
import com.security.platform.entity.BreachLog;
import com.security.platform.repository.BreachLogRepository;
import com.security.platform.utils.CryptoUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;

@Service
public class BreachCheckService {

    private static final Logger log = LoggerFactory.getLogger(BreachCheckService.class);

    private final WebClient hibpWebClient;
    private final BreachLogRepository breachLogRepository;
    private final CryptoUtils cryptoUtils;

    public BreachCheckService(WebClient hibpWebClient,
                               BreachLogRepository breachLogRepository,
                               CryptoUtils cryptoUtils) {
        this.hibpWebClient = hibpWebClient;
        this.breachLogRepository = breachLogRepository;
        this.cryptoUtils = cryptoUtils;
    }

    public BreachResponse checkBreach(String password) {
        String sha1Prefix = cryptoUtils.getSHA1Prefix(password);
        String sha1Suffix = cryptoUtils.getSHA1Suffix(password);
        try {
            String response = hibpWebClient.get()
                .uri("/range/" + sha1Prefix)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(5))
                .block();

            long breachCount = parseBreachCount(response, sha1Suffix);
            boolean compromised = breachCount > 0;
            String riskLevel = determineRiskLevel(breachCount);

            saveBreachLog(sha1Prefix + sha1Suffix, breachCount, riskLevel);

            return BreachResponse.builder()
                .compromised(compromised)
                .breachCount(breachCount)
                .riskLevel(riskLevel)
                .sha1Prefix(sha1Prefix)
                .message(compromised
                    ? String.format("This password appeared in %d data breach(es). Change it immediately!", breachCount)
                    : "Good news — this password was not found in any known data breaches.")
                .build();

        } catch (Exception e) {
            log.error("HIBP API check failed: {}", e.getMessage());
            return BreachResponse.builder()
                .compromised(false)
                .breachCount(0)
                .riskLevel("UNKNOWN")
                .message("Breach check service temporarily unavailable. Please try again later.")
                .build();
        }
    }

    private long parseBreachCount(String response, String suffix) {
        if (response == null) return 0;
        for (String line : response.split("\n")) {
            String[] parts = line.split(":");
            if (parts.length == 2 && parts[0].trim().equalsIgnoreCase(suffix)) {
                try { return Long.parseLong(parts[1].trim()); } catch (NumberFormatException e) { return 0; }
            }
        }
        return 0;
    }

    private String determineRiskLevel(long count) {
        if (count == 0) return "NONE";
        if (count < 10) return "LOW";
        if (count < 100) return "MEDIUM";
        if (count < 10000) return "HIGH";
        return "CRITICAL";
    }

    private void saveBreachLog(String hash, long breachCount, String riskLevel) {
        try {
            BreachLog breachLog = BreachLog.builder()
                .passwordHash(hash)
                .breachCount(breachCount)
                .riskLevel(riskLevel)
                .build();
            breachLogRepository.save(breachLog);
        } catch (Exception e) {
            log.warn("Could not save breach log: {}", e.getMessage());
        }
    }
}
