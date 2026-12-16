package com.karina.prriskanalyzer.dto;

import java.util.List;

public class AiRiskResponse {

    private String summary;
    private List<AiRiskFinding> findings;

    public AiRiskResponse() {
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<AiRiskFinding> getFindings() {
        return findings;
    }

    public void setFindings(List<AiRiskFinding> findings) {
        this.findings = findings;
    }
}