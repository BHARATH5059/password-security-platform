package com.security.platform.repository;

import com.security.platform.entity.PasswordAnalysisLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface PasswordAnalysisLogRepository extends JpaRepository<PasswordAnalysisLog, Long> {

    @Query("SELECT AVG(p.score) FROM PasswordAnalysisLog p")
    Double findAverageScore();

    @Query("SELECT COUNT(p) FROM PasswordAnalysisLog p WHERE p.score < 40")
    Long countWeakPasswords();

    @Query("SELECT COUNT(p) FROM PasswordAnalysisLog p WHERE p.score >= 70")
    Long countStrongPasswords();

    @Query("SELECT AVG(p.entropy) FROM PasswordAnalysisLog p")
    Double findAverageEntropy();

    @Query("SELECT COUNT(p) FROM PasswordAnalysisLog p WHERE p.isCompromised = true")
    Long countCompromisedPasswords();

    @Query("SELECT p.strength, COUNT(p) FROM PasswordAnalysisLog p GROUP BY p.strength")
    List<Object[]> countByStrength();

    @Query("SELECT p FROM PasswordAnalysisLog p ORDER BY p.analysisTimestamp DESC LIMIT 100")
    List<PasswordAnalysisLog> findRecentAnalyses();

    @Query("SELECT FLOOR(p.entropy / 10) * 10, COUNT(p) FROM PasswordAnalysisLog p GROUP BY FLOOR(p.entropy / 10) * 10 ORDER BY 1")
    List<Object[]> getEntropyDistribution();
}
