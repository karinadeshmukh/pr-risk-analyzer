
package com.karina.prriskanalyzer.controller;

import com.karina.prriskanalyzer.service.GitHubService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
