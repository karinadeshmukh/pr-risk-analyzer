
package com.karina.prriskanalyzer.service;

import com.karina.prriskanalyzer.entity.RiskAnalysis;
import com.karina.prriskanalyzer.entity.RiskFinding;
import com.karina.prriskanalyzer.repository.RiskAnalysisRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RiskAnalysisService {

    private final RiskAnalysisRepository analysisRepository;

    public RiskAnalysisService(RiskAnalysisRepository analysisRepository) {
        this.analysisRepository = analysisRepository;
    }

    @Transactional
    public RiskAnalysis saveAnalysis(
            RiskAnalysis analysis,
            List<RiskFinding> findings) {

        if (findings != null) {
            analysis.setFindings(findings);

            for (RiskFinding finding : findings) {
                finding.setRiskAnalysis(analysis);
            }
        }

        return analysisRepository.save(analysis);
    }

    public List<RiskAnalysis> getAllAnalyses() {
        return analysisRepository.findAll();
    }
    public List<RiskAnalysis> getAnalysesByPullRequestId(Long pullRequestId) {
        return analysisRepository.findByPullRequestId(pullRequestId);
    }
}
