package com.karina.prriskanalyzer.repository;

import com.karina.prriskanalyzer.entity.PullRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PullRequestRepository extends JpaRepository<PullRequest, Long> {

    Optional<PullRequest> findByRepositoryNameAndGithubPrNumber(
            String repositoryName,
            Integer githubPrNumber
    );
}