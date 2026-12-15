
package com.karina.prriskanalyzer.repository;

import com.karina.prriskanalyzer.entity.RiskAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RiskAnalysisRepository extends JpaRepository<RiskAnalysis, Long> {

    List<RiskAnalysis> findByPullRequestId(Long pullRequestId);

}
