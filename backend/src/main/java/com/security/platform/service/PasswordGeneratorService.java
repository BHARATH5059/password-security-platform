package com.security.platform.service;

import com.security.platform.dto.PasswordDTOs.GenerateRequest;
import com.security.platform.dto.PasswordDTOs.GenerateResponse;
import com.security.platform.utils.PasswordAnalysisUtils;
import com.security.platform.utils.PasswordGeneratorUtils;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PasswordGeneratorService {

    private final PasswordGeneratorUtils generatorUtils;
    private final PasswordAnalysisUtils analysisUtils;

    public PasswordGeneratorService(PasswordGeneratorUtils generatorUtils,
                                     PasswordAnalysisUtils analysisUtils) {
        this.generatorUtils = generatorUtils;
        this.analysisUtils = analysisUtils;
    }

    public GenerateResponse generatePasswords(GenerateRequest request) {
        int count  = Math.min(request.getCount(), 10);
        int length = Math.max(8, Math.min(128, request.getLength()));

        List<String> passwords = generatorUtils.generatePasswords(
            count, length,
            request.isIncludeUppercase(),
            request.isIncludeLowercase(),
            request.isIncludeDigits(),
            request.isIncludeSymbols()
        );

        double avgEntropy = passwords.stream()
            .mapToDouble(analysisUtils::calculateEntropy)
            .average().orElse(0);

        int sampleScore   = passwords.isEmpty() ? 0 : analysisUtils.calculateScore(passwords.get(0));
        String strengthRating = analysisUtils.getStrengthLabel(sampleScore);

        return GenerateResponse.builder()
            .passwords(passwords)
            .length(length)
            .averageEntropy(Math.round(avgEntropy * 100.0) / 100.0)
            .strengthRating(strengthRating)
            .build();
    }
}
