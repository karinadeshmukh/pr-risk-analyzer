
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.service.WebhookProcessingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/github/webhook")
public class GitHubWebhookController {

    private final WebhookProcessingService webhookProcessingService;

    public GitHubWebhookController(
            WebhookProcessingService webhookProcessingService) {
        this.webhookProcessingService = webhookProcessingService;
    }

    @PostMapping
    public ResponseEntity<String> receiveWebhook(
            @RequestHeader("X-GitHub-Event") String event,
            @RequestBody Map<String, Object> payload) {

        System.out.println("GitHub Event Received: " + event);

        if (!"pull_request".equals(event)) {
            return ResponseEntity.ok("Event ignored");
        }

        String action = (String) payload.get("action");

        if (!"opened".equals(action)
                && !"synchronize".equals(action)
                && !"reopened".equals(action)) {
            return ResponseEntity.ok("Pull request action ignored");
        }

        Map<String, Object> repository =
                (Map<String, Object>) payload.get("repository");

        Object pullNumber = payload.get("number");

        if (repository == null || pullNumber == null) {
            return ResponseEntity.badRequest()
                    .body("Missing repository or pull request number");
        }

        String repositoryName = (String) repository.get("full_name");

        if (repositoryName == null) {
            return ResponseEntity.badRequest()
                    .body("Invalid repository name");
        }

        String[] parts = repositoryName.split("/", 2);

        if (parts.length != 2) {
            return ResponseEntity.badRequest()
                    .body("Invalid repository name");
        }

        int number = Integer.parseInt(pullNumber.toString());

        webhookProcessingService.processPullRequest(
                action, parts[0], parts[1], number);

        return ResponseEntity.accepted()
                .body("Pull request submitted for processing");
    }
}
