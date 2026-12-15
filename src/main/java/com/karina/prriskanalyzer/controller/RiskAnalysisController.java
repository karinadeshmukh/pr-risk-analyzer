
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.entity.PullRequest;
import com.karina.prriskanalyzer.entity.RiskAnalysis;
import com.karina.prriskanalyzer.entity.RiskFinding;

import com.karina.prriskanalyzer.repository.PullRequestRepository;
import com.karina.prriskanalyzer.repository.RiskAnalysisRepository;

import com.karina.prriskanalyzer.service.RiskAnalysisService;
import com.karina.prriskanalyzer.service.RiskScoringService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

@RestController
@RequestMapping("/api/risk-analyses")
public class RiskAnalysisController {

    private final RiskAnalysisService analysisService;
    private final RiskAnalysisRepository analysisRepository;
    private final PullRequestRepository pullRequestRepository;
    private final RiskScoringService riskScoringService;

    public RiskAnalysisController(
            RiskAnalysisService analysisService,
            RiskAnalysisRepository analysisRepository,
            PullRequestRepository pullRequestRepository,
            RiskScoringService riskScoringService) {

        this.analysisService = analysisService;
        this.analysisRepository = analysisRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.riskScoringService = riskScoringService;
    }

    // Create Risk Analysis with automatic scoring
    @PostMapping
    public RiskAnalysis createAnalysis(
            @Valid @RequestBody AnalysisRequest request) {

        PullRequest pullRequest = pullRequestRepository
                .findById(request.getPullRequestId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pull request not found"));

        RiskAnalysis analysis = new RiskAnalysis();

        analysis.setPullRequest(pullRequest);
        analysis.setSummary(request.getSummary());

        List<RiskFinding> findings = request.getFindings();

        int score = riskScoringService.calculateRiskScore(findings);
        String level = riskScoringService.calculateRiskLevel(score);

        analysis.setRiskScore(score);
        analysis.setRiskLevel(level);

        return analysisService.saveAnalysis(analysis, findings);
    }

    // Get all Risk Analyses
    @GetMapping
    public List<RiskAnalysis> getAllAnalyses() {
        return analysisService.getAllAnalyses();
    }

    // Get Risk Analyses by Pull Request ID
    @GetMapping("/pull-request/{pullRequestId}")
    public List<RiskAnalysis> getAnalysesByPullRequestId(
            @PathVariable Long pullRequestId) {

        return analysisService.getAnalysesByPullRequestId(pullRequestId);
    }

    // Get Risk Analysis by ID
    @GetMapping("/{id}")
    public ResponseEntity<RiskAnalysis> getAnalysisById(
            @PathVariable Long id) {

        return analysisRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Request DTO
    public static class AnalysisRequest {

        @NotNull(message = "Pull Request ID is required")
        @Positive(message = "Pull Request ID must be positive")
        private Long pullRequestId;

        @NotBlank(message = "Summary is required")
        private String summary;

        @Valid
        @NotEmpty(message = "At least one finding is required")
        private List<RiskFinding> findings;

        public Long getPullRequestId() {
            return pullRequestId;
        }

        public void setPullRequestId(Long pullRequestId) {
            this.pullRequestId = pullRequestId;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public List<RiskFinding> getFindings() {
            return findings;
        }

        public void setFindings(List<RiskFinding> findings) {
            this.findings = findings;
        }
    }
}