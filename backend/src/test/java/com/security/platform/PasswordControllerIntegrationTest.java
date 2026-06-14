package com.security.platform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.platform.dto.PasswordDTOs.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Password API Integration Tests")
class PasswordControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // =========================================================
    // POST /api/analyze
    // =========================================================

    @Test
    @DisplayName("POST /api/analyze — should return analysis for valid password")
    void shouldAnalyzePassword() throws Exception {
        AnalyzeRequest request = new AnalyzeRequest("MySecure@Pass123!", null);

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.score").isNumber())
            .andExpect(jsonPath("$.data.strength").isString())
            .andExpect(jsonPath("$.data.entropy").isNumber())
            .andExpect(jsonPath("$.data.estimatedCrackTime").isString())
            .andExpect(jsonPath("$.data.recommendations").isArray())
            .andExpect(jsonPath("$.data.weaknesses").isArray());
    }

    @Test
    @DisplayName("POST /api/analyze — score should be between 0 and 100")
    void scoreShouldBeInRange() throws Exception {
        AnalyzeRequest request = new AnalyzeRequest("test", null);

        MvcResult result = mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andReturn();

        String body = result.getResponse().getContentAsString();
        int score = objectMapper.readTree(body).path("data").path("score").asInt();
        assertThat(score).isBetween(0, 100);
    }

    @Test
    @DisplayName("POST /api/analyze — common password should be flagged")
    void commonPasswordShouldBeFlagged() throws Exception {
        AnalyzeRequest request = new AnalyzeRequest("123456", null);

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.score").value(lessThan(20)));
    }

    @Test
    @DisplayName("POST /api/analyze — blank password should return 400")
    void blankPasswordShouldReturn400() throws Exception {
        AnalyzeRequest request = new AnalyzeRequest("", null);

        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/analyze — null password should return 400")
    void nullPasswordShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": null}"))
            .andExpect(status().isBadRequest());
    }

    // =========================================================
    // POST /api/generate
    // =========================================================

    @Test
    @DisplayName("POST /api/generate — should return generated passwords")
    void shouldGeneratePasswords() throws Exception {
        GenerateRequest request = new GenerateRequest();
        request.setLength(16);
        request.setIncludeUppercase(true);
        request.setIncludeLowercase(true);
        request.setIncludeDigits(true);
        request.setIncludeSymbols(true);
        request.setCount(3);

        mockMvc.perform(post("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.passwords").isArray())
            .andExpect(jsonPath("$.data.passwords", hasSize(3)))
            .andExpect(jsonPath("$.data.length").value(16))
            .andExpect(jsonPath("$.data.averageEntropy").isNumber())
            .andExpect(jsonPath("$.data.strengthRating").isString());
    }

    @Test
    @DisplayName("POST /api/generate — each password should have correct length")
    void generatedPasswordsShouldHaveCorrectLength() throws Exception {
        GenerateRequest request = new GenerateRequest();
        request.setLength(20);
        request.setIncludeUppercase(true);
        request.setIncludeLowercase(true);
        request.setIncludeDigits(true);
        request.setIncludeSymbols(false);
        request.setCount(5);

        MvcResult result = mockMvc.perform(post("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andReturn();

        String body = result.getResponse().getContentAsString();
        var passwords = objectMapper.readTree(body).path("data").path("passwords");
        passwords.forEach(pw -> assertThat(pw.asText()).hasSize(20));
    }

    @Test
    @DisplayName("POST /api/generate — count should be capped at 10")
    void countShouldBeCapped() throws Exception {
        GenerateRequest request = new GenerateRequest();
        request.setLength(12);
        request.setIncludeUppercase(true);
        request.setIncludeLowercase(true);
        request.setIncludeDigits(true);
        request.setIncludeSymbols(true);
        request.setCount(100);

        mockMvc.perform(post("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.passwords", hasSize(lessThanOrEqualTo(10))));
    }

    // =========================================================
    // POST /api/hash
    // =========================================================

    @Test
    @DisplayName("POST /api/hash — should return hashes for all algorithms")
    void shouldHashWithAllAlgorithms() throws Exception {
        HashRequest request = new HashRequest("hello",
            java.util.List.of("MD5", "SHA-1", "SHA-256", "SHA-512", "BCrypt"));

        mockMvc.perform(post("/api/hash")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.originalText").value("hello"))
            .andExpect(jsonPath("$.data.hashes.MD5").isString())
            .andExpect(jsonPath("$.data.hashes['SHA-1']").isString())
            .andExpect(jsonPath("$.data.hashes['SHA-256']").isString())
            .andExpect(jsonPath("$.data.hashes['SHA-512']").isString())
            .andExpect(jsonPath("$.data.hashes.BCrypt").isString())
            .andExpect(jsonPath("$.data.descriptions").isMap());
    }

    @Test
    @DisplayName("POST /api/hash — MD5 known value")
    void shouldProduceKnownMD5() throws Exception {
        HashRequest request = new HashRequest("hello", java.util.List.of("MD5"));

        mockMvc.perform(post("/api/hash")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.hashes.MD5")
                .value("5d41402abc4b2a76b9719d911017c592"));
    }

    @Test
    @DisplayName("POST /api/hash — blank text should return 400")
    void blankTextShouldReturn400ForHash() throws Exception {
        HashRequest request = new HashRequest("", null);

        mockMvc.perform(post("/api/hash")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    // =========================================================
    // GET /api/dashboard
    // =========================================================

    @Test
    @DisplayName("GET /api/dashboard — should return dashboard data")
    void shouldReturnDashboardData() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.totalAnalyses").isNumber())
            .andExpect(jsonPath("$.data.averageScore").isNumber())
            .andExpect(jsonPath("$.data.weakPasswordPercentage").isNumber())
            .andExpect(jsonPath("$.data.strongPasswordPercentage").isNumber());
    }

    // =========================================================
    // GET /api/health
    // =========================================================

    @Test
    @DisplayName("GET /api/health — should return OK")
    void shouldReturnHealth() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }
}
