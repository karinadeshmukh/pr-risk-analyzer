
package com.karina.prriskanalyzer.service;

import com.karina.prriskanalyzer.entity.RiskFinding;
import org.springframework.stereotype.Service;

import java.util.List;
//Test change for GitHub PR Risk Analyzer
@Service
public class RiskScoringService {

    public int calculateRiskScore(List<RiskFinding> findings) {

        int score = 0;

        if (findings == null) {
            return 0;
        }

        for (RiskFinding finding : findings) {

            switch (finding.getSeverity().toUpperCase()) {

                case "CRITICAL":
                    score += 40;
                    break;

                case "HIGH":
                    score += 25;
                    break;

                case "MEDIUM":
                    score += 15;
                    break;

                case "LOW":
                    score += 5;
                    break;

                default:
                    break;
            }
        }

        return Math.min(score, 100);
    }

    public String calculateRiskLevel(int score) {

        if (score >= 80) {
            return "CRITICAL";
        } else if (score >= 60) {
            return "HIGH";
        } else if (score >= 30) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }
}
