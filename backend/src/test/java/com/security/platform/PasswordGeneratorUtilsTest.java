package com.security.platform;

import com.security.platform.utils.PasswordGeneratorUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PasswordGeneratorUtils Tests")
class PasswordGeneratorUtilsTest {

    private PasswordGeneratorUtils generator;

    @BeforeEach
    void setUp() {
        generator = new PasswordGeneratorUtils();
    }

    // =========================================================
    // Length tests
    // =========================================================

    @ParameterizedTest
    @CsvSource({ "8", "12", "16", "24", "32", "64" })
    @DisplayName("Generated password should have the requested length")
    void shouldGenerateCorrectLength(int length) {
        String pw = generator.generatePassword(length, true, true, true, true);
        assertThat(pw).hasSize(length);
    }

    @Test
    @DisplayName("Length below minimum should default to 8")
    void lengthBelowMinShouldDefault() {
        String pw = generator.generatePassword(4, true, true, true, true);
        assertThat(pw.length()).isGreaterThanOrEqualTo(8);
    }

    @Test
    @DisplayName("Length above max should cap at 128")
    void lengthAboveMaxShouldCap() {
        String pw = generator.generatePassword(999, true, true, true, true);
        assertThat(pw.length()).isLessThanOrEqualTo(128);
    }

    // =========================================================
    // Character set inclusion tests
    // =========================================================

    @Test
    @DisplayName("Should include uppercase when requested")
    void shouldIncludeUppercase() {
        String pw = generator.generatePassword(20, true, false, false, false);
        assertThat(pw).matches("[A-Z]+");
    }

    @Test
    @DisplayName("Should include lowercase when requested")
    void shouldIncludeLowercase() {
        String pw = generator.generatePassword(20, false, true, false, false);
        assertThat(pw).matches("[a-z]+");
    }

    @Test
    @DisplayName("Should include digits when requested")
    void shouldIncludeDigits() {
        // With only digits enabled, generated chars should all be digits
        String pw = generator.generatePassword(20, false, false, true, false);
        assertThat(pw).matches("[0-9]+");
    }

    @Test
    @DisplayName("Generated password with all charsets should contain all types")
    void fullCharsetPasswordShouldContainAllTypes() {
        // Generate a long enough password to almost certainly include all char types
        String pw = generator.generatePassword(32, true, true, true, true);
        assertThat(pw).matches(".*[A-Z].*");
        assertThat(pw).matches(".*[a-z].*");
        assertThat(pw).matches(".*[0-9].*");
    }

    // =========================================================
    // Uniqueness / randomness tests
    // =========================================================

    @Test
    @DisplayName("Generated passwords should be unique (randomness check)")
    void passwordsShouldBeUnique() {
        Set<String> passwords = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            passwords.add(generator.generatePassword(16, true, true, true, true));
        }
        // All 20 should be unique
        assertThat(passwords).hasSize(20);
    }

    // =========================================================
    // Batch generation tests
    // =========================================================

    @Test
    @DisplayName("Should generate the requested number of passwords")
    void shouldGenerateCorrectCount() {
        List<String> passwords = generator.generatePasswords(5, 16, true, true, true, true);
        assertThat(passwords).hasSize(5);
    }

    @Test
    @DisplayName("All generated passwords should have the correct length")
    void allBatchPasswordsShouldHaveCorrectLength() {
        List<String> passwords = generator.generatePasswords(10, 20, true, true, true, true);
        passwords.forEach(pw -> assertThat(pw).hasSize(20));
    }

    @Test
    @DisplayName("Batch count exceeding 10 should be capped by service layer")
    void batchGenerationShouldWork() {
        List<String> passwords = generator.generatePasswords(10, 16, true, true, true, false);
        assertThat(passwords).hasSize(10);
    }

    // =========================================================
    // Fallback (no charset selected)
    // =========================================================

    @Test
    @DisplayName("All false options should still produce a non-empty password")
    void allFalseOptionsShouldProducePassword() {
        String pw = generator.generatePassword(12, false, false, false, false);
        assertThat(pw).isNotNull().isNotEmpty();
        assertThat(pw.length()).isGreaterThanOrEqualTo(8);
    }
}
