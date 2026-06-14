package com.security.platform.service;

import com.security.platform.dto.PasswordDTOs.AnalysisResponse;
import com.security.platform.entity.PasswordAnalysisLog;
import com.security.platform.repository.PasswordAnalysisLogRepository;
import com.security.platform.utils.PasswordAnalysisUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PasswordAnalyzerService {

    private static final Logger log = LoggerFactory.getLogger(PasswordAnalyzerService.class);

    private final PasswordAnalysisUtils analysisUtils;
    private final PasswordAnalysisLogRepository analysisLogRepository;

    public PasswordAnalyzerService(PasswordAnalysisUtils analysisUtils,
                                    PasswordAnalysisLogRepository analysisLogRepository) {
        this.analysisUtils = analysisUtils;
        this.analysisLogRepository = analysisLogRepository;
    }

    @Transactional
    public AnalysisResponse analyzePassword(String password) {
        log.info("Analyzing password of length: {}", password.length());

        boolean hasUpper   = analysisUtils.hasUppercase(password);
        boolean hasLower   = analysisUtils.hasLowercase(password);
        boolean hasDigits  = analysisUtils.hasDigits(password);
        boolean hasSpecial = analysisUtils.hasSpecialChars(password);
        boolean isCommon   = analysisUtils.isCommonPassword(password);
        boolean hasKeyboard    = analysisUtils.hasKeyboardPattern(password);
        boolean hasSequential  = analysisUtils.hasSequentialPattern(password);
        boolean hasRepeated    = analysisUtils.hasRepeatedChars(password);
        boolean hasWeakWord    = analysisUtils.containsWeakWord(password);

        int score          = analysisUtils.calculateScore(password);
        String strength    = analysisUtils.getStrengthLabel(score);
        double entropy     = analysisUtils.calculateEntropy(password);
        String crackTime   = analysisUtils.calculateCrackTime(entropy);
        String secLevel    = analysisUtils.getSecurityLevel(entropy);
        int charsetSize    = analysisUtils.calculateCharsetSize(password);
        List<String> recommendations = analysisUtils.getRecommendations(password);
        List<String> weaknesses      = analysisUtils.getWeaknesses(password);

        saveAnalysisLog(score, entropy, strength, weaknesses,
            hasUpper, hasLower, hasDigits, hasSpecial, password.length(), false);

        return AnalysisResponse.builder()
            .score(score)
            .strength(strength)
            .entropy(Math.round(entropy * 100.0) / 100.0)
            .estimatedCrackTime(crackTime)
            .securityLevel(secLevel)
            .hasUppercase(hasUpper)
            .hasLowercase(hasLower)
            .hasDigits(hasDigits)
            .hasSpecialChars(hasSpecial)
            .isCommonPassword(isCommon)
            .hasKeyboardPattern(hasKeyboard)
            .hasSequentialPattern(hasSequential)
            .hasRepeatedChars(hasRepeated)
            .isDictionaryWord(hasWeakWord)
            .length(password.length())
            .characterSetSize(charsetSize)
            .recommendations(recommendations)
            .weaknesses(weaknesses)
            .isCompromised(false)
            .breachCount(0)
            .build();
    }

    private void saveAnalysisLog(int score, double entropy, String strength,
                                  List<String> weaknesses, boolean hasUpper, boolean hasLower,
                                  boolean hasDigits, boolean hasSpecial, int length, boolean compromised) {
        try {
            String weaknessStr = weaknesses.stream().collect(Collectors.joining(", "));
            PasswordAnalysisLog entry = PasswordAnalysisLog.builder()
                .score(score)
                .entropy(entropy)
                .strength(strength)
                .weaknesses(weaknessStr)
                .hasUpper(hasUpper)
                .hasLower(hasLower)
                .hasDigit(hasDigits)
                .hasSpecial(hasSpecial)
                .passwordLength(length)
                .isCompromised(compromised)
                .build();
            analysisLogRepository.save(entry);
        } catch (Exception e) {
            log.warn("Could not save analysis log: {}", e.getMessage());
        }
    }
}
