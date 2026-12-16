
package com.karina.prriskanalyzer.service;

import com.karina.prriskanalyzer.entity.RiskyFile;
import com.karina.prriskanalyzer.entity.RiskFinding;
import com.karina.prriskanalyzer.repository.RiskyFileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RiskyFileService {

    private final RiskyFileRepository riskyFileRepository;

    public RiskyFileService(RiskyFileRepository riskyFileRepository) {
        this.riskyFileRepository = riskyFileRepository;
    }

    @Transactional
    public void updateRiskyFileHistory(
            String repositoryName,
            List<RiskFinding> findings) {

        if (findings == null || findings.isEmpty()) {
            return;
        }

        Map<String, List<RiskFinding>> groupedFindings =
                findings.stream()
                        .filter(f -> f.getFileName() != null
                                && !f.getFileName().isBlank())
                        .collect(Collectors.groupingBy(
                                RiskFinding::getFileName));

        for (Map.Entry<String, List<RiskFinding>> entry :
                groupedFindings.entrySet()) {

            String fileName = entry.getKey();
            List<RiskFinding> fileFindings = entry.getValue();

            RiskyFile riskyFile = riskyFileRepository
                    .findByRepositoryNameAndFileName(
                            repositoryName, fileName)
                    .orElseGet(() -> {
                        RiskyFile newFile = new RiskyFile();
                        newFile.setRepositoryName(repositoryName);
                        newFile.setFileName(fileName);
                        newFile.setTotalFindings(0);
                        newFile.setCriticalCount(0);
                        newFile.setHighCount(0);
                        newFile.setMediumCount(0);
                        newFile.setLowCount(0);
                        return newFile;
                    });

            for (RiskFinding finding : fileFindings) {

                riskyFile.setTotalFindings(
                        riskyFile.getTotalFindings() + 1);

                String severity = finding.getSeverity();

                if ("CRITICAL".equalsIgnoreCase(severity)) {
                    riskyFile.setCriticalCount(
                            riskyFile.getCriticalCount() + 1);
                } else if ("HIGH".equalsIgnoreCase(severity)) {
                    riskyFile.setHighCount(
                            riskyFile.getHighCount() + 1);
                } else if ("MEDIUM".equalsIgnoreCase(severity)) {
                    riskyFile.setMediumCount(
                            riskyFile.getMediumCount() + 1);
                } else if ("LOW".equalsIgnoreCase(severity)) {
                    riskyFile.setLowCount(
                            riskyFile.getLowCount() + 1);
                }
            }

            riskyFile.setLastDetectedAt(LocalDateTime.now());
            riskyFileRepository.save(riskyFile);
        }
    }

    public List<RiskyFile> getAllRiskyFiles() {
        return riskyFileRepository.findAllByOrderByTotalFindingsDesc();
    }

    public List<RiskyFile> getRiskyFilesByRepository(
            String repositoryName) {

        return riskyFileRepository.findByRepositoryName(repositoryName);
    }
}
