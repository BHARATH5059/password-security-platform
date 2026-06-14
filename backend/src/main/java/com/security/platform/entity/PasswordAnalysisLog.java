package com.security.platform.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_analysis_logs")
public class PasswordAnalysisLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private Double entropy;

    @Column(nullable = false, length = 20)
    private String strength;

    @Column(length = 500)
    private String weaknesses;

    @Column(name = "has_upper")
    private Boolean hasUpper;

    @Column(name = "has_lower")
    private Boolean hasLower;

    @Column(name = "has_digit")
    private Boolean hasDigit;

    @Column(name = "has_special")
    private Boolean hasSpecial;

    @Column(name = "password_length")
    private Integer passwordLength;

    @Column(name = "is_compromised")
    private Boolean isCompromised;

    @CreationTimestamp
    @Column(name = "analysis_timestamp", updatable = false)
    private LocalDateTime analysisTimestamp;

    public PasswordAnalysisLog() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final PasswordAnalysisLog o = new PasswordAnalysisLog();
        public Builder score(Integer v) { o.score = v; return this; }
        public Builder entropy(Double v) { o.entropy = v; return this; }
        public Builder strength(String v) { o.strength = v; return this; }
        public Builder weaknesses(String v) { o.weaknesses = v; return this; }
        public Builder hasUpper(Boolean v) { o.hasUpper = v; return this; }
        public Builder hasLower(Boolean v) { o.hasLower = v; return this; }
        public Builder hasDigit(Boolean v) { o.hasDigit = v; return this; }
        public Builder hasSpecial(Boolean v) { o.hasSpecial = v; return this; }
        public Builder passwordLength(Integer v) { o.passwordLength = v; return this; }
        public Builder isCompromised(Boolean v) { o.isCompromised = v; return this; }
        public PasswordAnalysisLog build() { return o; }
    }

    public Long getId() { return id; }
    public Integer getScore() { return score; }
    public void setScore(Integer v) { this.score = v; }
    public Double getEntropy() { return entropy; }
    public void setEntropy(Double v) { this.entropy = v; }
    public String getStrength() { return strength; }
    public void setStrength(String v) { this.strength = v; }
    public String getWeaknesses() { return weaknesses; }
    public void setWeaknesses(String v) { this.weaknesses = v; }
    public Boolean getHasUpper() { return hasUpper; }
    public Boolean getHasLower() { return hasLower; }
    public Boolean getHasDigit() { return hasDigit; }
    public Boolean getHasSpecial() { return hasSpecial; }
    public Integer getPasswordLength() { return passwordLength; }
    public Boolean getIsCompromised() { return isCompromised; }
    public LocalDateTime getAnalysisTimestamp() { return analysisTimestamp; }
}
