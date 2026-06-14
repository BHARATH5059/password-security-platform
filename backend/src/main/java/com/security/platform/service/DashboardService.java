package com.security.platform.service;

import com.security.platform.dto.PasswordDTOs.DashboardResponse;
import com.security.platform.repository.PasswordAnalysisLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);
    private final PasswordAnalysisLogRepository analysisLogRepository;

    public DashboardService(PasswordAnalysisLogRepository analysisLogRepository) {
        this.analysisLogRepository = analysisLogRepository;
    }

    public DashboardResponse getDashboardData() {
        long total          = analysisLogRepository.count();
        Double avgScore     = analysisLogRepository.findAverageScore();
        long weakCount      = analysisLogRepository.countWeakPasswords();
        long strongCount    = analysisLogRepository.countStrongPasswords();
        Double avgEntropy   = analysisLogRepository.findAverageEntropy();
        long compromisedCount = analysisLogRepository.countCompromisedPasswords();

        double weakPct   = total > 0 ? (weakCount   * 100.0 / total) : 0;
        double strongPct = total > 0 ? (strongCount * 100.0 / total) : 0;

        List<Object[]> rawStrength = analysisLogRepository.countByStrength();
        List<Map<String, Object>> strengthDist = new ArrayList<>();
        for (Object[] row : rawStrength) {
            Map<String, Object> item = new HashMap<>();
            item.put("name",  row[0]);
            item.put("value", row[1]);
            strengthDist.add(item);
        }

        List<Object[]> rawEntropy = analysisLogRepository.getEntropyDistribution();
        List<Map<String, Object>> entropyDist = new ArrayList<>();
        for (Object[] row : rawEntropy) {
            Map<String, Object> item = new HashMap<>();
            double rangeStart = row[0] != null ? ((Number) row[0]).doubleValue() : 0;
            item.put("range", String.format("%.0f-%.0f bits", rangeStart, rangeStart + 10));
            item.put("count", row[1]);
            entropyDist.add(item);
        }

        return DashboardResponse.builder()
            .totalAnalyses(total)
            .averageScore(avgScore   != null ? Math.round(avgScore   * 10.0) / 10.0 : 0)
            .weakPasswordCount(weakCount)
            .strongPasswordCount(strongCount)
            .weakPasswordPercentage(Math.round(weakPct   * 10.0) / 10.0)
            .strongPasswordPercentage(Math.round(strongPct * 10.0) / 10.0)
            .averageEntropy(avgEntropy != null ? Math.round(avgEntropy * 10.0) / 10.0 : 0)
            .compromisedCount(compromisedCount)
            .strengthDistribution(strengthDist)
            .entropyDistribution(entropyDist)
            .recentTrend(generateRecentTrend())
            .build();
    }

    private List<Map<String, Object>> generateRecentTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        String[] days = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        for (String day : days) {
            Map<String, Object> item = new HashMap<>();
            item.put("day", day);
            item.put("analyses", 0);
            trend.add(item);
        }
        return trend;
    }
}
