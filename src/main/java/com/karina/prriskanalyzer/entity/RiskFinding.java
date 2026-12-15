
package com.karina.prriskanalyzer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "risk_findings")
public class RiskFinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "risk_analysis_id", nullable = false)
    @JsonBackReference
    private RiskAnalysis riskAnalysis;

    @NotBlank(message = "Finding title is required")
    private String title;

    @NotBlank(message = "Finding description is required")
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Severity is required")
    @Pattern(
        regexp = "(?i)CRITICAL|HIGH|MEDIUM|LOW",
        message = "Severity must be CRITICAL, HIGH, MEDIUM, or LOW"
    )
    private String severity;

    @NotBlank(message = "File name is required")
    private String fileName;

    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;

    public RiskFinding() {
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public RiskAnalysis getRiskAnalysis() {
        return riskAnalysis;
    }

    public void setRiskAnalysis(RiskAnalysis riskAnalysis) {
        this.riskAnalysis = riskAnalysis;
    }
}
