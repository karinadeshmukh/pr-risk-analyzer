
package com.karina.prriskanalyzer.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.karina.prriskanalyzer.dto.AiRiskFinding;
import com.karina.prriskanalyzer.dto.AiRiskResponse;

import com.karina.prriskanalyzer.entity.PullRequest;
import com.karina.prriskanalyzer.entity.RiskAnalysis;
import com.karina.prriskanalyzer.entity.RiskFinding;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiRiskAnalysisService {

    private final ChatClient geminiChatClient;
    private final ChatClient ollamaChatClient;
    private final ObjectMapper objectMapper;
    private final RiskAnalysisService riskAnalysisService;
    private final RiskScoringService riskScoringService;
    private final GitHubService gitHubService;
    private final RiskyFileService riskyFileService;

    public AiRiskAnalysisService(
            @Qualifier("geminiChatClient") ChatClient geminiChatClient,
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
            ObjectMapper objectMapper,
            RiskAnalysisService riskAnalysisService,
            RiskScoringService riskScoringService,
            GitHubService gitHubService,
            RiskyFileService riskyFileService) {

        this.geminiChatClient = geminiChatClient;
        this.ollamaChatClient = ollamaChatClient;
        this.objectMapper = objectMapper;
        this.riskAnalysisService = riskAnalysisService;
        this.riskScoringService = riskScoringService;
        this.gitHubService = gitHubService;
        this.riskyFileService = riskyFileService;
    }

    public RiskAnalysis analyzePullRequest(
            PullRequest pullRequest,
            String diff,
            String provider,
            String owner,
            String repo,
            int pullNumber) {

        ChatClient selectedClient;

        if ("gemini".equalsIgnoreCase(provider)) {
            selectedClient = geminiChatClient;
        } else if ("ollama".equalsIgnoreCase(provider)) {
            selectedClient = ollamaChatClient;
        } else {
            throw new IllegalArgumentException(
                    "Provider must be gemini or ollama");
        }

        String prompt = """
                You are an expert application security code reviewer.

                Analyze the following GitHub Pull Request diff.

                Identify genuine security vulnerabilities such as:
                - SQL Injection
                - Cross-Site Scripting (XSS)
                - Authentication and authorization issues
                - Missing input validation
                - Insecure data handling
                - Hardcoded secrets
                - Sensitive information exposure

                Return ONLY valid JSON.
                Do not use Markdown code blocks.

                Use exactly this JSON structure:

                {
                  "summary": "Short overall security analysis",
                  "findings": [
                    {
                      "title": "Issue title",
                      "description": "Explain the vulnerability",
                      "severity": "HIGH",
                      "fileName": "Example.java",
                      "lineNumber": 10
                    }
                  ]
                }

                Severity must be CRITICAL, HIGH, MEDIUM, or LOW.

                Only report issues supported by the supplied code.
                Use line numbers from changed lines where possible.
                If no security issues are found, return an empty findings array.

                GitHub Pull Request Diff:
                """ + diff;

        try {

            // Step 1: Get AI response

            String aiResponse = selectedClient
                    .prompt()
                    .user(prompt)
                    .call()
                    .content();

            if (aiResponse == null || aiResponse.isBlank()) {
                throw new IllegalStateException(
                        "AI returned an empty response");
            }

            // Step 2: Clean AI response

            aiResponse = aiResponse.trim()
                    .replaceAll("^```(?:json)?\\s*", "")
                    .replaceAll("\\s*```$", "");

            // Step 3: Parse JSON response

            AiRiskResponse parsedResponse =
                    objectMapper.readValue(
                            aiResponse, AiRiskResponse.class);

            if (parsedResponse == null) {
                throw new IllegalStateException(
                        "Could not parse AI response");
            }

            // Step 4: Convert AI findings into database entities

            List<RiskFinding> findings = new ArrayList<>();

            if (parsedResponse.getFindings() != null) {

                for (AiRiskFinding aiFinding :
                        parsedResponse.getFindings()) {

                    if (aiFinding == null
                            || aiFinding.getTitle() == null
                            || aiFinding.getDescription() == null
                            || aiFinding.getSeverity() == null
                            || aiFinding.getFileName() == null
                            || aiFinding.getLineNumber() == null
                            || aiFinding.getLineNumber() < 1) {

                        continue;
                    }

                    String severity =
                            aiFinding.getSeverity().toUpperCase();

                    if (!List.of(
                            "CRITICAL",
                            "HIGH",
                            "MEDIUM",
                            "LOW"
                    ).contains(severity)) {

                        continue;
                    }

                    RiskFinding finding = new RiskFinding();

                    finding.setTitle(aiFinding.getTitle());
                    finding.setDescription(
                            aiFinding.getDescription());
                    finding.setSeverity(severity);
                    finding.setFileName(aiFinding.getFileName());
                    finding.setLineNumber(
                            aiFinding.getLineNumber());

                    findings.add(finding);
                }
            }

            // Step 5: Calculate risk score

            int score =
                    riskScoringService.calculateRiskScore(findings);

            // Step 6: Create risk analysis entity

            RiskAnalysis analysis = new RiskAnalysis();

            analysis.setPullRequest(pullRequest);
            analysis.setSummary(parsedResponse.getSummary());
            analysis.setRiskScore(score);

            analysis.setRiskLevel(
                    riskScoringService.calculateRiskLevel(score));

            // Step 7: Save analysis in PostgreSQL

            RiskAnalysis savedAnalysis =
                    riskAnalysisService.saveAnalysis(
                            analysis, findings);

            System.out.println(
                    "AI risk analysis saved successfully.");

            // Step 8: Update risky file history

            try {

                riskyFileService.updateRiskyFileHistory(
                        pullRequest.getRepositoryName(),
                        findings
                );

                System.out.println(
                        "Risky file history updated successfully.");

            } catch (Exception historyError) {

                System.err.println(
                        "Risk analysis saved, but risky file history update failed: "
                                + historyError.getMessage());

                historyError.printStackTrace();
            }

            // Step 9: Generate and post GitHub comment

            try {

                String comment =
                        buildGitHubComment(savedAnalysis);

                gitHubService.postPullRequestComment(
                        owner,
                        repo,
                        pullNumber,
                        comment);

                System.out.println(
                        "GitHub PR comment posted successfully.");

            } catch (Exception commentError) {

                System.err.println(
                        "Analysis saved, but GitHub comment failed: "
                                + commentError.getMessage());

                commentError.printStackTrace();
            }

            return savedAnalysis;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to analyze pull request: "
                            + e.getMessage(), e);
        }
    }

    // Generate Markdown comment for GitHub PR

    private String buildGitHubComment(RiskAnalysis analysis) {

        StringBuilder comment = new StringBuilder();

        comment.append("## PR Risk Analysis\n\n");

        comment.append("**Risk Score:** ")
                .append(analysis.getRiskScore())
                .append("/100\n\n");

        comment.append("**Risk Level:** ")
                .append(analysis.getRiskLevel())
                .append("\n\n");

        comment.append("### Summary\n")
                .append(analysis.getSummary())
                .append("\n\n");

        comment.append("### Security Findings\n");

        if (analysis.getFindings() == null
                || analysis.getFindings().isEmpty()) {

            comment.append(
                    "No security issues were identified.\n");

        } else {

            for (RiskFinding finding :
                    analysis.getFindings()) {

                comment.append("- **")
                        .append(finding.getSeverity())
                        .append(" — ")
                        .append(finding.getTitle())
                        .append("**\n");

                comment.append("  - File: `")
                        .append(finding.getFileName())
                        .append("`\n");

                comment.append("  - Line: ")
                        .append(finding.getLineNumber())
                        .append("\n");

                comment.append("  - ")
                        .append(finding.getDescription())
                        .append("\n\n");
            }
        }

        comment.append("\n---\n");

        comment.append(
                "*Automated analysis powered by PR Risk Analyzer.*");

        return comment.toString();
    }
}
