
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.entity.PullRequest;
import com.karina.prriskanalyzer.service.PullRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pull-requests")
@CrossOrigin(origins = "*")
public class PullRequestController {

    private final PullRequestService service;

    public PullRequestController(PullRequestService service) {
        this.service = service;
    }

    // Create a pull request
    @PostMapping
    public PullRequest createPullRequest(@RequestBody PullRequest pullRequest) {
        return service.savePullRequest(pullRequest);
    }

    // Get all pull requests
    @GetMapping
    public List<PullRequest> getAllPullRequests() {
        return service.getAllPullRequests();
    }

    // Get pull request by ID
    @GetMapping("/{id}")
    public ResponseEntity<PullRequest> getPullRequestById(@PathVariable Long id) {
        return service.getPullRequestById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete pull request
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePullRequest(@PathVariable Long id) {
        service.deletePullRequest(id);
        return ResponseEntity.noContent().build();
    }
}
