
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.service.GitHubService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/github")
public class GitHubController {

    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/user")
    public String getAuthenticatedUser() {
        return gitHubService.getAuthenticatedUser();
    }

    @GetMapping("/repos/{owner}/{repo}/pulls")
    public String getPullRequests(
            @PathVariable String owner,
            @PathVariable String repo) {
        return gitHubService.getPullRequests(owner, repo);
    }

    @GetMapping("/repos/{owner}/{repo}/pulls/{pullNumber}/files")
    public String getPullRequestFiles(
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {
        return gitHubService.getPullRequestFiles(owner, repo, pullNumber);
    }

    @GetMapping("/repos/{owner}/{repo}/pulls/{pullNumber}/diff")
    public String getPullRequestDiff(
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber) {
        return gitHubService.getPullRequestDiff(owner, repo, pullNumber);
    }
}
