
package com.karina.prriskanalyzer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import java.util.Map;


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
    

public String getPullRequestFiles(String owner, String repo, int pullNumber) {

    return restClient.get()
            .uri("/repos/{owner}/{repo}/pulls/{pullNumber}/files",
                    owner, repo, pullNumber)
            .retrieve()
            .body(String.class);
}

public String getPullRequestDiff(String owner, String repo, int pullNumber) {

    return restClient.get()
            .uri("/repos/{owner}/{repo}/pulls/{pullNumber}",
                    owner, repo, pullNumber)
            .accept(MediaType.valueOf("application/vnd.github.diff"))
            .retrieve()
            .body(String.class);
}

public String getPullRequestDetails(
        String owner,
        String repo,
        int pullNumber) {

    return restClient.get()
            .uri("/repos/{owner}/{repo}/pulls/{pullNumber}",
                    owner, repo, pullNumber)
            .retrieve()
            .body(String.class);
}


public void postPullRequestComment(
        String owner,
        String repo,
        int pullNumber,
        String comment) {

    restClient.post()
            .uri("/repos/{owner}/{repo}/issues/{pullNumber}/comments",
                    owner, repo, pullNumber)
            .body(Map.of("body", comment))
            .retrieve()
            .toBodilessEntity();
}


}
