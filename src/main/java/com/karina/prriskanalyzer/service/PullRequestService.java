
package com.karina.prriskanalyzer.service;

import com.karina.prriskanalyzer.entity.PullRequest;
import com.karina.prriskanalyzer.repository.PullRequestRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PullRequestService {

    private final PullRequestRepository repository;

    public PullRequestService(PullRequestRepository repository) {
        this.repository = repository;
    }

    // Create or update pull request
    public PullRequest savePullRequest(PullRequest pullRequest) {
        return repository.save(pullRequest);
    }

    // Get all pull requests
    public List<PullRequest> getAllPullRequests() {
        return repository.findAll();
    }

    // Get pull request by ID
    public Optional<PullRequest> getPullRequestById(Long id) {
        return repository.findById(id);
    }

    // Delete pull request
    public void deletePullRequest(Long id) {
        repository.deleteById(id);
    }
}
