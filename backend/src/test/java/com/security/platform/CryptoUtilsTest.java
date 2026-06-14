package com.security.platform;

import com.security.platform.utils.CryptoUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CryptoUtils Tests")
class CryptoUtilsTest {

    private CryptoUtils cryptoUtils;

    @BeforeEach
    void setUp() {
        cryptoUtils = new CryptoUtils();
    }

    // =========================================================
    // MD5
    // =========================================================

    @Test
    @DisplayName("MD5 should produce 32 hex chars")
    void md5ShouldProduce32Chars() {
        assertThat(cryptoUtils.hashMD5("hello")).hasSize(32);
    }

    @Test
    @DisplayName("MD5 should be deterministic")
    void md5ShouldBeDeterministic() {
        assertThat(cryptoUtils.hashMD5("test")).isEqualTo(cryptoUtils.hashMD5("test"));
    }

    @Test
    @DisplayName("MD5 known hash for 'hello'")
    void md5KnownHash() {
        assertThat(cryptoUtils.hashMD5("hello")).isEqualTo("5d41402abc4b2a76b9719d911017c592");
    }

    // =========================================================
    // SHA-1
    // =========================================================

    @Test
    @DisplayName("SHA-1 should produce 40 hex chars")
    void sha1ShouldProduce40Chars() {
        assertThat(cryptoUtils.hashSHA1("hello")).hasSize(40);
    }

    @Test
    @DisplayName("SHA-1 known hash for 'hello'")
    void sha1KnownHash() {
        assertThat(cryptoUtils.hashSHA1("hello")).isEqualTo("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d");
    }

    @Test
    @DisplayName("SHA-1 prefix should be first 5 chars uppercased")
    void sha1PrefixShouldBeFirst5Chars() {
        String full = cryptoUtils.hashSHA1("hello").toUpperCase();
        String prefix = cryptoUtils.getSHA1Prefix("hello");
        assertThat(prefix).isEqualTo(full.substring(0, 5));
    }

    @Test
    @DisplayName("SHA-1 suffix should be chars after position 5")
    void sha1SuffixShouldBeCorrect() {
        String full = cryptoUtils.hashSHA1("hello").toUpperCase();
        String suffix = cryptoUtils.getSHA1Suffix("hello");
        assertThat(suffix).isEqualTo(full.substring(5));
    }

    // =========================================================
    // SHA-256
    // =========================================================

    @Test
    @DisplayName("SHA-256 should produce 64 hex chars")
    void sha256ShouldProduce64Chars() {
        assertThat(cryptoUtils.hashSHA256("hello")).hasSize(64);
    }

    @Test
    @DisplayName("SHA-256 known hash for 'hello'")
    void sha256KnownHash() {
        assertThat(cryptoUtils.hashSHA256("hello"))
            .isEqualTo("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824");
    }

    // =========================================================
    // SHA-512
    // =========================================================

    @Test
    @DisplayName("SHA-512 should produce 128 hex chars")
    void sha512ShouldProduce128Chars() {
        assertThat(cryptoUtils.hashSHA512("hello")).hasSize(128);
    }

    // =========================================================
    // BCrypt
    // =========================================================

    @Test
    @DisplayName("BCrypt hash should start with $2a$")
    void bcryptShouldStartWithPrefix() {
        assertThat(cryptoUtils.hashBCrypt("password")).startsWith("$2a$");
    }

    @Test
    @DisplayName("BCrypt same input produces different hashes (salted)")
    void bcryptShouldBeSalted() {
        String hash1 = cryptoUtils.hashBCrypt("password");
        String hash2 = cryptoUtils.hashBCrypt("password");
        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    @DisplayName("BCrypt verify should work correctly")
    void bcryptVerifyShouldWork() {
        String hash = cryptoUtils.hashBCrypt("mySecret");
        assertThat(cryptoUtils.verifyBCrypt("mySecret", hash)).isTrue();
        assertThat(cryptoUtils.verifyBCrypt("wrongPass", hash)).isFalse();
    }

    // =========================================================
    // Salt generation
    // =========================================================

    @Test
    @DisplayName("Salt should be non-null and non-empty")
    void saltShouldBeGenerated() {
        String salt = cryptoUtils.generateSalt();
        assertThat(salt).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("Each salt should be unique")
    void saltsShouldBeUnique() {
        assertThat(cryptoUtils.generateSalt()).isNotEqualTo(cryptoUtils.generateSalt());
    }

    // =========================================================
    // Different inputs → different hashes
    // =========================================================

    @ParameterizedTest
    @ValueSource(strings = {"password", "admin", "hello", "test123"})
    @DisplayName("Each input should produce a unique SHA-256 hash")
    void differentInputsShouldProduceDifferentHashes(String input) {
        String hash1 = cryptoUtils.hashSHA256(input);
        String hash2 = cryptoUtils.hashSHA256(input + "x");
        assertThat(hash1).isNotEqualTo(hash2);
    }
}
