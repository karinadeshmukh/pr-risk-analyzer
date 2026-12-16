
package com.karina.prriskanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.karina.prriskanalyzer.entity.PullRequest;
import com.karina.prriskanalyzer.repository.PullRequestRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.karina.prriskanalyzer.entity.RiskAnalysis;
import com.karina.prriskanalyzer.entity.RiskFinding;

@Service
public class WebhookProcessingService {

    private final GitHubService gitHubService;
    private final PullRequestRepository pullRequestRepository;
    private final AiRiskAnalysisService aiRiskAnalysisService;
    private final ObjectMapper objectMapper;

    public WebhookProcessingService(
            GitHubService gitHubService,
            PullRequestRepository pullRequestRepository,
            AiRiskAnalysisService aiRiskAnalysisService,
            ObjectMapper objectMapper) {

        this.gitHubService = gitHubService;
        this.pullRequestRepository = pullRequestRepository;
        this.aiRiskAnalysisService = aiRiskAnalysisService;
        this.objectMapper = objectMapper;
    }

    @Async
    public void processPullRequest(
            String action,
            String owner,
            String repo,
            int pullNumber) {

        System.out.println("================================");
        System.out.println("ASYNC PR PROCESSING STARTED");
        System.out.println("Action: " + action);
        System.out.println("Repository: " + owner + "/" + repo);
        System.out.println("Pull Request: #" + pullNumber);

        try {
            String repositoryName = owner + "/" + repo;

            // Step 1: Fetch PR details from GitHub
            String details = gitHubService.getPullRequestDetails(
                    owner, repo, pullNumber);

            JsonNode prJson = objectMapper.readTree(details);

            // Step 2: Find or create the local PR record
            PullRequest pullRequest = pullRequestRepository
                    .findByRepositoryNameAndGithubPrNumber(
                            repositoryName, pullNumber)
                    .orElseGet(PullRequest::new);

            pullRequest.setGithubPrNumber(pullNumber);
            pullRequest.setRepositoryName(repositoryName);
            pullRequest.setTitle(prJson.path("title").asText("Untitled PR"));
            pullRequest.setDescription(
                    prJson.path("body").asText(""));
            pullRequest.setAuthor(
                    prJson.path("user").path("login").asText("Unknown"));
            pullRequest.setStatus(
                    prJson.path("state").asText("unknown"));

            pullRequest = pullRequestRepository.save(pullRequest);

            System.out.println("PR details saved successfully.");

            // Step 3: Fetch changed files
            String files = gitHubService.getPullRequestFiles(
                    owner, repo, pullNumber);

            System.out.println("Changed files fetched successfully.");
            System.out.println("Files response length: " + files.length());

            // Step 4: Fetch PR diff
            String diff = gitHubService.getPullRequestDiff(
                    owner, repo, pullNumber);

            System.out.println("PR diff fetched successfully.");
            System.out.println("Diff length: " + diff.length());

            // Step 5: Analyze diff using Gemini
            aiRiskAnalysisService.analyzePullRequest(
                    pullRequest, diff, "gemini", owner, repo, pullNumber);

            System.out.println("AI risk analysis saved successfully.");

        } catch (Exception e) {
            System.err.println("PR processing failed: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("ASYNC PR PROCESSING FINISHED");
        System.out.println("================================");
    }
    
    private String buildGitHubComment(RiskAnalysis analysis) {

        StringBuilder comment = new StringBuilder();

        comment.append("## 🔍 PR Risk Analysis\n\n");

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

        if (analysis.getFindings() == null ||
                analysis.getFindings().isEmpty()) {

            comment.append("No security issues were identified in this pull request.\n");

        } else {

            for (RiskFinding finding : analysis.getFindings()) {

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
        comment.append("*Automated analysis powered by PR Risk Analyzer.*");

        return comment.toString();
    }
}
