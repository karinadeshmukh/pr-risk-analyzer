
package com.karina.prriskanalyzer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GitHubService {

    private final RestClient restClient;

    public GitHubService(
            @Value("${github.api.base-url}") String baseUrl,
            @Value("${github.token}") String githubToken) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + githubToken)
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        "application/vnd.github+json")
                .defaultHeader(
                        "X-GitHub-Api-Version",
                        "2022-11-28")
                .build();
    }

    public String getAuthenticatedUser() {

        return restClient.get()
                .uri("/user")
                .retrieve()
                .body(String.class);
    }
    
    public String getPullRequests(String owner, String repo) {

        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls?state=all",
                        owner, repo)
                .retrieve()
                .body(String.class);
    }
}
