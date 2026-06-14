package com.security.platform;

import com.security.platform.utils.PasswordAnalysisUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Password Analysis Utils Tests")
class PasswordAnalysisUtilsTest {

    private PasswordAnalysisUtils utils;

    @BeforeEach
    void setUp() {
        utils = new PasswordAnalysisUtils();
        utils.loadDatasets(); // triggers @PostConstruct manually
    }

    // =========================================================
    // Character detection tests
    // =========================================================

    @Test
    @DisplayName("Should detect uppercase letters")
    void shouldDetectUppercase() {
        assertThat(utils.hasUppercase("Hello")).isTrue();
        assertThat(utils.hasUppercase("hello")).isFalse();
    }

    @Test
    @DisplayName("Should detect lowercase letters")
    void shouldDetectLowercase() {
        assertThat(utils.hasLowercase("hello")).isTrue();
        assertThat(utils.hasLowercase("HELLO")).isFalse();
    }

    @Test
    @DisplayName("Should detect digits")
    void shouldDetectDigits() {
        assertThat(utils.hasDigits("pass1")).isTrue();
        assertThat(utils.hasDigits("pass")).isFalse();
    }

    @Test
    @DisplayName("Should detect special characters")
    void shouldDetectSpecialChars() {
        assertThat(utils.hasSpecialChars("pass!")).isTrue();
        assertThat(utils.hasSpecialChars("pass123")).isFalse();
    }

    // =========================================================
    // Pattern detection tests
    // =========================================================

    @ParameterizedTest
    @ValueSource(strings = {"qwerty", "asdfgh", "zxcvbn", "123456qwerty"})
    @DisplayName("Should detect keyboard patterns")
    void shouldDetectKeyboardPatterns(String password) {
        assertThat(utils.hasKeyboardPattern(password)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc123", "xyz456", "passwordabc"})
    @DisplayName("Should detect sequential patterns")
    void shouldDetectSequentialPatterns(String password) {
        assertThat(utils.hasSequentialPattern(password)).isTrue();
    }

    @Test
    @DisplayName("Should detect repeated characters")
    void shouldDetectRepeatedChars() {
        assertThat(utils.hasRepeatedChars("aaabbb")).isTrue();
        assertThat(utils.hasRepeatedChars("aabbcc")).isFalse(); // only 2x is allowed
    }

    // =========================================================
    // Charset & entropy tests
    // =========================================================

    @ParameterizedTest
    @CsvSource({
        "hello, 26",         // lowercase only
        "HELLO, 26",         // uppercase only
        "Hello, 52",         // upper + lower
        "Hello1, 62",        // upper + lower + digit
        "Hello1!, 94",       // all types
    })
    @DisplayName("Should calculate correct charset size")
    void shouldCalculateCharsetSize(String password, int expected) {
        assertThat(utils.calculateCharsetSize(password)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Entropy should increase with length")
    void entropyShouldIncreaseWithLength() {
        double short_ = utils.calculateEntropy("abc");
        double long_  = utils.calculateEntropy("abcdefghijklmno");
        assertThat(long_).isGreaterThan(short_);
    }

    @Test
    @DisplayName("Entropy should be positive")
    void entropyShouldBePositive() {
        assertThat(utils.calculateEntropy("hello")).isGreaterThan(0);
    }

    // =========================================================
    // Score tests
    // =========================================================

    @Test
    @DisplayName("Score should be between 0 and 100")
    void scoreShouldBeInRange() {
        String[] passwords = {"a", "pass", "qwerty", "MyP@ssw0rd123!", "x$9Km!qP#2LrTv8nWz"};
        for (String pw : passwords) {
            int score = utils.calculateScore(pw);
            assertThat(score).isBetween(0, 100);
        }
    }

    @Test
    @DisplayName("Strong password should score higher than weak")
    void strongShouldScoreHigher() {
        int weakScore  = utils.calculateScore("password");
        int strongScore = utils.calculateScore("x$9Km!qP#2LrTv8nWz");
        assertThat(strongScore).isGreaterThan(weakScore);
    }

    @Test
    @DisplayName("Common password should score very low")
    void commonPasswordShouldScoreLow() {
        int score = utils.calculateScore("123456");
        assertThat(score).isLessThan(20);
    }

    // =========================================================
    // Strength label tests
    // =========================================================

    @ParameterizedTest
    @CsvSource({
        "0, Very Weak",
        "10, Very Weak",
        "25, Weak",
        "50, Fair",
        "70, Good",
        "85, Strong",
        "95, Very Strong",
    })
    @DisplayName("Should return correct strength label")
    void shouldReturnCorrectStrengthLabel(int score, String expected) {
        assertThat(utils.getStrengthLabel(score)).isEqualTo(expected);
    }

    // =========================================================
    // Crack time tests
    // =========================================================

    @Test
    @DisplayName("Low entropy should crack instantly")
    void lowEntropyShouldCrackInstantly() {
        String crackTime = utils.calculateCrackTime(5.0);
        assertThat(crackTime).isEqualTo("Instantly");
    }

    @Test
    @DisplayName("High entropy should take centuries")
    void highEntropyShouldTakeCenturies() {
        String crackTime = utils.calculateCrackTime(200.0);
        assertThat(crackTime).isEqualTo("Centuries");
    }

    // =========================================================
    // Recommendation tests
    // =========================================================

    @Test
    @DisplayName("Weak password should have recommendations")
    void weakPasswordShouldHaveRecommendations() {
        assertThat(utils.getRecommendations("pass")).isNotEmpty();
    }

    @Test
    @DisplayName("Good password should have fewer recommendations")
    void goodPasswordShouldHaveFewerRecommendations() {
        int weak = utils.getRecommendations("pass").size();
        int good = utils.getRecommendations("Str0ng@Pass#2024").size();
        assertThat(good).isLessThan(weak);
    }
}
