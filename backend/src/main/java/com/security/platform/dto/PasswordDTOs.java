package com.security.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

public class PasswordDTOs {

    public static class AnalyzeRequest {
        @NotBlank(message = "Password cannot be blank")
        @Size(max = 1000, message = "Password too long")
        private String password;
        private Long userId;

        public AnalyzeRequest() {}
        public AnalyzeRequest(String password, Long userId) { this.password = password; this.userId = userId; }
        public String getPassword() { return password; }
        public void setPassword(String p) { this.password = p; }
        public Long getUserId() { return userId; }
        public void setUserId(Long u) { this.userId = u; }
    }

    public static class GenerateRequest {
        private int length = 16;
        private boolean includeUppercase = true;
        private boolean includeLowercase = true;
        private boolean includeDigits = true;
        private boolean includeSymbols = true;
        private int count = 1;

        public GenerateRequest() {}
        public GenerateRequest(int length, boolean includeUppercase, boolean includeLowercase,
                               boolean includeDigits, boolean includeSymbols, int count) {
            this.length = length;
            this.includeUppercase = includeUppercase;
            this.includeLowercase = includeLowercase;
            this.includeDigits = includeDigits;
            this.includeSymbols = includeSymbols;
            this.count = count;
        }
        public int getLength() { return length; }
        public void setLength(int v) { this.length = v; }
        public boolean isIncludeUppercase() { return includeUppercase; }
        public void setIncludeUppercase(boolean v) { this.includeUppercase = v; }
        public boolean isIncludeLowercase() { return includeLowercase; }
        public void setIncludeLowercase(boolean v) { this.includeLowercase = v; }
        public boolean isIncludeDigits() { return includeDigits; }
        public void setIncludeDigits(boolean v) { this.includeDigits = v; }
        public boolean isIncludeSymbols() { return includeSymbols; }
        public void setIncludeSymbols(boolean v) { this.includeSymbols = v; }
        public int getCount() { return count; }
        public void setCount(int v) { this.count = v; }
    }

    public static class BreachCheckRequest {
        @NotBlank(message = "Password cannot be blank")
        private String password;

        public BreachCheckRequest() {}
        public BreachCheckRequest(String p) { this.password = p; }
        public String getPassword() { return password; }
        public void setPassword(String p) { this.password = p; }
    }

    public static class HashRequest {
        @NotBlank(message = "Text cannot be blank")
        @Size(max = 500, message = "Text too long")
        private String text;
        private List<String> algorithms;

        public HashRequest() {}
        public HashRequest(String text, List<String> algorithms) { this.text = text; this.algorithms = algorithms; }
        public String getText() { return text; }
        public void setText(String v) { this.text = v; }
        public List<String> getAlgorithms() { return algorithms; }
        public void setAlgorithms(List<String> v) { this.algorithms = v; }
    }

    // ===== RESPONSE DTOs =====

    public static class AnalysisResponse {
        private int score;
        private String strength;
        private double entropy;
        private String estimatedCrackTime;
        private String securityLevel;
        private boolean hasUppercase;
        private boolean hasLowercase;
        private boolean hasDigits;
        private boolean hasSpecialChars;
        private boolean isCommonPassword;
        private boolean hasKeyboardPattern;
        private boolean hasSequentialPattern;
        private boolean hasRepeatedChars;
        private boolean isDictionaryWord;
        private int length;
        private int characterSetSize;
        private List<String> recommendations;
        private List<String> weaknesses;
        private boolean isCompromised;
        private long breachCount;

        public AnalysisResponse() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final AnalysisResponse o = new AnalysisResponse();
            public Builder score(int v) { o.score=v; return this; }
            public Builder strength(String v) { o.strength=v; return this; }
            public Builder entropy(double v) { o.entropy=v; return this; }
            public Builder estimatedCrackTime(String v) { o.estimatedCrackTime=v; return this; }
            public Builder securityLevel(String v) { o.securityLevel=v; return this; }
            public Builder hasUppercase(boolean v) { o.hasUppercase=v; return this; }
            public Builder hasLowercase(boolean v) { o.hasLowercase=v; return this; }
            public Builder hasDigits(boolean v) { o.hasDigits=v; return this; }
            public Builder hasSpecialChars(boolean v) { o.hasSpecialChars=v; return this; }
            public Builder isCommonPassword(boolean v) { o.isCommonPassword=v; return this; }
            public Builder hasKeyboardPattern(boolean v) { o.hasKeyboardPattern=v; return this; }
            public Builder hasSequentialPattern(boolean v) { o.hasSequentialPattern=v; return this; }
            public Builder hasRepeatedChars(boolean v) { o.hasRepeatedChars=v; return this; }
            public Builder isDictionaryWord(boolean v) { o.isDictionaryWord=v; return this; }
            public Builder length(int v) { o.length=v; return this; }
            public Builder characterSetSize(int v) { o.characterSetSize=v; return this; }
            public Builder recommendations(List<String> v) { o.recommendations=v; return this; }
            public Builder weaknesses(List<String> v) { o.weaknesses=v; return this; }
            public Builder isCompromised(boolean v) { o.isCompromised=v; return this; }
            public Builder breachCount(long v) { o.breachCount=v; return this; }
            public AnalysisResponse build() { return o; }
        }
        public int getScore() { return score; }
        public String getStrength() { return strength; }
        public double getEntropy() { return entropy; }
        public String getEstimatedCrackTime() { return estimatedCrackTime; }
        public String getSecurityLevel() { return securityLevel; }
        public boolean isHasUppercase() { return hasUppercase; }
        public boolean isHasLowercase() { return hasLowercase; }
        public boolean isHasDigits() { return hasDigits; }
        public boolean isHasSpecialChars() { return hasSpecialChars; }
        public boolean isCommonPassword() { return isCommonPassword; }
        public boolean isHasKeyboardPattern() { return hasKeyboardPattern; }
        public boolean isHasSequentialPattern() { return hasSequentialPattern; }
        public boolean isHasRepeatedChars() { return hasRepeatedChars; }
        public boolean isDictionaryWord() { return isDictionaryWord; }
        public int getLength() { return length; }
        public int getCharacterSetSize() { return characterSetSize; }
        public List<String> getRecommendations() { return recommendations; }
        public List<String> getWeaknesses() { return weaknesses; }
        public boolean isCompromised() { return isCompromised; }
        public long getBreachCount() { return breachCount; }
    }

    public static class GenerateResponse {
        private List<String> passwords;
        private int length;
        private double averageEntropy;
        private String strengthRating;

        public GenerateResponse() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final GenerateResponse o = new GenerateResponse();
            public Builder passwords(List<String> v) { o.passwords=v; return this; }
            public Builder length(int v) { o.length=v; return this; }
            public Builder averageEntropy(double v) { o.averageEntropy=v; return this; }
            public Builder strengthRating(String v) { o.strengthRating=v; return this; }
            public GenerateResponse build() { return o; }
        }
        public List<String> getPasswords() { return passwords; }
        public int getLength() { return length; }
        public double getAverageEntropy() { return averageEntropy; }
        public String getStrengthRating() { return strengthRating; }
    }

    public static class BreachResponse {
        private boolean compromised;
        private long breachCount;
        private String riskLevel;
        private String message;
        private String sha1Prefix;

        public BreachResponse() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final BreachResponse o = new BreachResponse();
            public Builder compromised(boolean v) { o.compromised=v; return this; }
            public Builder breachCount(long v) { o.breachCount=v; return this; }
            public Builder riskLevel(String v) { o.riskLevel=v; return this; }
            public Builder message(String v) { o.message=v; return this; }
            public Builder sha1Prefix(String v) { o.sha1Prefix=v; return this; }
            public BreachResponse build() { return o; }
        }
        public boolean isCompromised() { return compromised; }
        public long getBreachCount() { return breachCount; }
        public String getRiskLevel() { return riskLevel; }
        public String getMessage() { return message; }
        public String getSha1Prefix() { return sha1Prefix; }
    }

    public static class HashResponse {
        private String originalText;
        private Map<String, String> hashes;
        private Map<String, String> descriptions;

        public HashResponse() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final HashResponse o = new HashResponse();
            public Builder originalText(String v) { o.originalText=v; return this; }
            public Builder hashes(Map<String, String> v) { o.hashes=v; return this; }
            public Builder descriptions(Map<String, String> v) { o.descriptions=v; return this; }
            public HashResponse build() { return o; }
        }
        public String getOriginalText() { return originalText; }
        public Map<String, String> getHashes() { return hashes; }
        public Map<String, String> getDescriptions() { return descriptions; }
    }

    public static class DashboardResponse {
        private long totalAnalyses;
        private double averageScore;
        private long weakPasswordCount;
        private long strongPasswordCount;
        private double weakPasswordPercentage;
        private double strongPasswordPercentage;
        private double averageEntropy;
        private long compromisedCount;
        private List<Map<String, Object>> strengthDistribution;
        private List<Map<String, Object>> entropyDistribution;
        private List<Map<String, Object>> recentTrend;

        public DashboardResponse() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final DashboardResponse o = new DashboardResponse();
            public Builder totalAnalyses(long v) { o.totalAnalyses=v; return this; }
            public Builder averageScore(double v) { o.averageScore=v; return this; }
            public Builder weakPasswordCount(long v) { o.weakPasswordCount=v; return this; }
            public Builder strongPasswordCount(long v) { o.strongPasswordCount=v; return this; }
            public Builder weakPasswordPercentage(double v) { o.weakPasswordPercentage=v; return this; }
            public Builder strongPasswordPercentage(double v) { o.strongPasswordPercentage=v; return this; }
            public Builder averageEntropy(double v) { o.averageEntropy=v; return this; }
            public Builder compromisedCount(long v) { o.compromisedCount=v; return this; }
            public Builder strengthDistribution(List<Map<String, Object>> v) { o.strengthDistribution=v; return this; }
            public Builder entropyDistribution(List<Map<String, Object>> v) { o.entropyDistribution=v; return this; }
            public Builder recentTrend(List<Map<String, Object>> v) { o.recentTrend=v; return this; }
            public DashboardResponse build() { return o; }
        }
        public long getTotalAnalyses() { return totalAnalyses; }
        public double getAverageScore() { return averageScore; }
        public long getWeakPasswordCount() { return weakPasswordCount; }
        public long getStrongPasswordCount() { return strongPasswordCount; }
        public double getWeakPasswordPercentage() { return weakPasswordPercentage; }
        public double getStrongPasswordPercentage() { return strongPasswordPercentage; }
        public double getAverageEntropy() { return averageEntropy; }
        public long getCompromisedCount() { return compromisedCount; }
        public List<Map<String, Object>> getStrengthDistribution() { return strengthDistribution; }
        public List<Map<String, Object>> getEntropyDistribution() { return entropyDistribution; }
        public List<Map<String, Object>> getRecentTrend() { return recentTrend; }
    }

    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private long timestamp;

        public ApiResponse() {}

        public static <T> ApiResponse<T> success(T data) {
            ApiResponse<T> r = new ApiResponse<>();
            r.success = true; r.data = data; r.timestamp = System.currentTimeMillis();
            return r;
        }
        public static <T> ApiResponse<T> success(String message, T data) {
            ApiResponse<T> r = new ApiResponse<>();
            r.success = true; r.message = message; r.data = data;
            r.timestamp = System.currentTimeMillis();
            return r;
        }
        public static <T> ApiResponse<T> error(String message) {
            ApiResponse<T> r = new ApiResponse<>();
            r.success = false; r.message = message; r.timestamp = System.currentTimeMillis();
            return r;
        }
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
        public long getTimestamp() { return timestamp; }
    }
}
