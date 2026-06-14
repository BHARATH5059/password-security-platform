package com.security.platform.controller;

import com.security.platform.dto.PasswordDTOs.*;
import com.security.platform.service.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PasswordController {

    private static final Logger log = LoggerFactory.getLogger(PasswordController.class);

    private final PasswordAnalyzerService analyzerService;
    private final PasswordGeneratorService generatorService;
    private final BreachCheckService breachCheckService;
    private final HashingService hashingService;
    private final DashboardService dashboardService;

    public PasswordController(PasswordAnalyzerService analyzerService,
                               PasswordGeneratorService generatorService,
                               BreachCheckService breachCheckService,
                               HashingService hashingService,
                               DashboardService dashboardService) {
        this.analyzerService = analyzerService;
        this.generatorService = generatorService;
        this.breachCheckService = breachCheckService;
        this.hashingService = hashingService;
        this.dashboardService = dashboardService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<AnalysisResponse>> analyzePassword(
            @Valid @RequestBody AnalyzeRequest request) {
        log.info("Analyze request received");
        AnalysisResponse result = analyzerService.analyzePassword(request.getPassword());
        return ResponseEntity.ok(ApiResponse.success("Analysis complete", result));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<GenerateResponse>> generatePassword(
            @Valid @RequestBody GenerateRequest request) {
        log.info("Generate request: length={}, count={}", request.getLength(), request.getCount());
        GenerateResponse result = generatorService.generatePasswords(request);
        return ResponseEntity.ok(ApiResponse.success("Passwords generated", result));
    }

    @PostMapping("/check-breach")
    public ResponseEntity<ApiResponse<BreachResponse>> checkBreach(
            @Valid @RequestBody BreachCheckRequest request) {
        log.info("Breach check request received");
        BreachResponse result = breachCheckService.checkBreach(request.getPassword());
        return ResponseEntity.ok(ApiResponse.success("Breach check complete", result));
    }

    @PostMapping("/hash")
    public ResponseEntity<ApiResponse<HashResponse>> hashText(
            @Valid @RequestBody HashRequest request) {
        log.info("Hash request for algorithms: {}", request.getAlgorithms());
        HashResponse result = hashingService.hashText(request);
        return ResponseEntity.ok(ApiResponse.success("Hashing complete", result));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        log.info("Dashboard data request");
        DashboardResponse result = dashboardService.getDashboardData();
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", result));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Service is running"));
    }
}
