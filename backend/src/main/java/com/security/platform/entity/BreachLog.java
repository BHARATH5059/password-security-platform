package com.security.platform.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "breach_logs")
public class BreachLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "breach_count")
    private Long breachCount;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @CreationTimestamp
    @Column(name = "checked_at", updatable = false)
    private LocalDateTime checkedAt;

    public BreachLog() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final BreachLog o = new BreachLog();
        public Builder passwordHash(String v) { o.passwordHash = v; return this; }
        public Builder breachCount(Long v) { o.breachCount = v; return this; }
        public Builder riskLevel(String v) { o.riskLevel = v; return this; }
        public BreachLog build() { return o; }
    }

    public Long getId() { return id; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String v) { this.passwordHash = v; }
    public Long getBreachCount() { return breachCount; }
    public void setBreachCount(Long v) { this.breachCount = v; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String v) { this.riskLevel = v; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
}
