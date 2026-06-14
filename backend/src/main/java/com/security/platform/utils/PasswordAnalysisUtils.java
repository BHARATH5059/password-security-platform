package com.security.platform.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;

@Component
public class PasswordAnalysisUtils {

    private static final Logger log = LoggerFactory.getLogger(PasswordAnalysisUtils.class);

    @Value("${datasets.path:./datasets}")
    private String datasetsPath;

    private Set<String> commonPasswords = new HashSet<>();
    private Set<String> keyboardPatterns = new HashSet<>();
    private Set<String> weakWords = new HashSet<>();

    private static final Pattern SEQUENTIAL_NUMBERS = Pattern.compile("(012|123|234|345|456|567|678|789|890|987|876|765|654|543|432|321|210)");
    private static final Pattern SEQUENTIAL_LETTERS = Pattern.compile("(abc|bcd|cde|def|efg|fgh|ghi|hij|ijk|jkl|klm|lmn|mno|nop|opq|pqr|qrs|rst|stu|tuv|uvw|vwx|wxy|xyz)", Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEATED_CHARS = Pattern.compile("(.)\\1{2,}");

    @PostConstruct
    public void loadDatasets() {
        loadCommonPasswords();
        loadKeyboardPatterns();
        loadWeakWords();
        log.info("Datasets loaded: {} common passwords, {} keyboard patterns, {} weak words",
            commonPasswords.size(), keyboardPatterns.size(), weakWords.size());
    }

    private void loadCommonPasswords() {
        try {
            List<String> lines = loadFileLines("common_passwords.txt");
            lines.forEach(line -> commonPasswords.add(line.trim().toLowerCase()));
        } catch (Exception e) {
            log.warn("Could not load common_passwords.txt: {}", e.getMessage());
            commonPasswords.addAll(Arrays.asList(
                "123456","password","admin","welcome","qwerty","abc123",
                "letmein","monkey","master","dragon","sunshine","princess"));
        }
    }

    private void loadKeyboardPatterns() {
        try {
            List<String> lines = loadFileLines("keyboard_patterns.txt");
            lines.forEach(line -> keyboardPatterns.add(line.trim().toLowerCase()));
        } catch (Exception e) {
            log.warn("Could not load keyboard_patterns.txt: {}", e.getMessage());
            keyboardPatterns.addAll(Arrays.asList("qwerty","asdfgh","zxcvbn","123456","qwertyuiop"));
        }
    }

    private void loadWeakWords() {
        try {
            List<String> lines = loadFileLines("weak_words.txt");
            lines.forEach(line -> weakWords.add(line.trim().toLowerCase()));
        } catch (Exception e) {
            log.warn("Could not load weak_words.txt: {}", e.getMessage());
            weakWords.addAll(Arrays.asList("password","admin","root","login","welcome"));
        }
    }

    private List<String> loadFileLines(String filename) throws Exception {
        String filePath = datasetsPath + "/" + filename;
        if (Files.exists(Paths.get(filePath))) {
            return Files.readAllLines(Paths.get(filePath));
        }
        InputStream is = getClass().getResourceAsStream("/datasets/" + filename);
        if (is != null) {
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) lines.add(line);
                }
            }
            return lines;
        }
        throw new Exception("File not found: " + filename);
    }

    public boolean isCommonPassword(String password) { return commonPasswords.contains(password.toLowerCase()); }
    public boolean hasKeyboardPattern(String password) {
        String lower = password.toLowerCase();
        for (String p : keyboardPatterns) { if (lower.contains(p)) return true; }
        return false;
    }
    public boolean containsWeakWord(String password) {
        String lower = password.toLowerCase();
        for (String w : weakWords) { if (lower.contains(w)) return true; }
        return false;
    }
    public boolean hasSequentialPattern(String password) {
        String lower = password.toLowerCase();
        return SEQUENTIAL_NUMBERS.matcher(lower).find() || SEQUENTIAL_LETTERS.matcher(lower).find();
    }
    public boolean hasRepeatedChars(String password) { return REPEATED_CHARS.matcher(password).find(); }
    public boolean hasUppercase(String password) { return password.chars().anyMatch(Character::isUpperCase); }
    public boolean hasLowercase(String password) { return password.chars().anyMatch(Character::isLowerCase); }
    public boolean hasDigits(String password) { return password.chars().anyMatch(Character::isDigit); }
    public boolean hasSpecialChars(String password) { return password.chars().anyMatch(c -> !Character.isLetterOrDigit(c)); }

    public int calculateCharsetSize(String password) {
        int size = 0;
        if (hasUppercase(password)) size += 26;
        if (hasLowercase(password)) size += 26;
        if (hasDigits(password)) size += 10;
        if (hasSpecialChars(password)) size += 32;
        return size == 0 ? 1 : size;
    }

    public double calculateEntropy(String password) {
        int charsetSize = calculateCharsetSize(password);
        return password.length() * (Math.log(charsetSize) / Math.log(2));
    }

    public String calculateCrackTime(double entropy) {
        double guessesPerSecond = 1e10;
        double totalGuesses = Math.pow(2, entropy);
        double seconds = totalGuesses / guessesPerSecond;
        if (seconds < 1) return "Instantly";
        if (seconds < 60) return String.format("%.0f seconds", seconds);
        if (seconds < 3600) return String.format("%.0f minutes", seconds / 60);
        if (seconds < 86400) return String.format("%.0f hours", seconds / 3600);
        if (seconds < 2592000) return String.format("%.0f days", seconds / 86400);
        if (seconds < 31536000) return String.format("%.0f months", seconds / 2592000);
        if (seconds < 3153600000L) return String.format("%.0f years", seconds / 31536000);
        return "Centuries";
    }

    public String getSecurityLevel(double entropy) {
        if (entropy < 28) return "Very Weak";
        if (entropy < 36) return "Weak";
        if (entropy < 60) return "Moderate";
        if (entropy < 80) return "Strong";
        if (entropy < 100) return "Very Strong";
        return "Extreme";
    }

    public int calculateScore(String password) {
        if (password == null || password.isEmpty()) return 0;
        int score = 0;
        int len = password.length();
        if (len >= 8) score += 10;
        if (len >= 12) score += 10;
        if (len >= 16) score += 10;
        if (len >= 20) score += 5;
        if (hasUppercase(password)) score += 10;
        if (hasLowercase(password)) score += 10;
        if (hasDigits(password)) score += 10;
        if (hasSpecialChars(password)) score += 10;
        double entropy = calculateEntropy(password);
        if (entropy >= 50) score += 5;
        if (entropy >= 70) score += 5;
        if (entropy >= 90) score += 5;
        if (entropy >= 110) score += 5;
        long uniqueChars = password.chars().distinct().count();
        if (uniqueChars > password.length() * 0.6) score += 5;
        if (uniqueChars > password.length() * 0.8) score += 5;
        if (isCommonPassword(password)) score -= 50;
        if (hasKeyboardPattern(password)) score -= 15;
        if (hasSequentialPattern(password)) score -= 10;
        if (hasRepeatedChars(password)) score -= 10;
        if (containsWeakWord(password)) score -= 10;
        if (len < 8) score -= 30;
        if (len < 6) score -= 20;
        return Math.max(0, Math.min(100, score));
    }

    public String getStrengthLabel(int score) {
        if (score < 20) return "Very Weak";
        if (score < 40) return "Weak";
        if (score < 60) return "Fair";
        if (score < 80) return "Good";
        if (score < 90) return "Strong";
        return "Very Strong";
    }

    public List<String> getRecommendations(String password) {
        List<String> recs = new ArrayList<>();
        if (password.length() < 12) recs.add("Increase length to at least 12 characters");
        if (password.length() < 16) recs.add("Use 16+ characters for maximum security");
        if (!hasUppercase(password)) recs.add("Add uppercase letters (A-Z)");
        if (!hasLowercase(password)) recs.add("Add lowercase letters (a-z)");
        if (!hasDigits(password)) recs.add("Include numbers (0-9)");
        if (!hasSpecialChars(password)) recs.add("Add special characters (!@#$%^&*)");
        if (isCommonPassword(password)) recs.add("Avoid common/dictionary passwords");
        if (hasKeyboardPattern(password)) recs.add("Avoid keyboard patterns like 'qwerty'");
        if (hasSequentialPattern(password)) recs.add("Avoid sequential patterns like '123' or 'abc'");
        if (hasRepeatedChars(password)) recs.add("Avoid repeated characters like 'aaa'");
        if (containsWeakWord(password)) recs.add("Avoid common words like 'password' or 'admin'");
        if (recs.isEmpty()) recs.add("Great password! Consider using a password manager.");
        return recs;
    }

    public List<String> getWeaknesses(String password) {
        List<String> weaknesses = new ArrayList<>();
        if (password.length() < 8) weaknesses.add("Too short");
        if (isCommonPassword(password)) weaknesses.add("Common password");
        if (hasKeyboardPattern(password)) weaknesses.add("Keyboard pattern detected");
        if (hasSequentialPattern(password)) weaknesses.add("Sequential pattern detected");
        if (hasRepeatedChars(password)) weaknesses.add("Repeated characters");
        if (containsWeakWord(password)) weaknesses.add("Contains weak word");
        if (!hasUppercase(password)) weaknesses.add("No uppercase letters");
        if (!hasLowercase(password)) weaknesses.add("No lowercase letters");
        if (!hasDigits(password)) weaknesses.add("No digits");
        if (!hasSpecialChars(password)) weaknesses.add("No special characters");
        return weaknesses;
    }
}
