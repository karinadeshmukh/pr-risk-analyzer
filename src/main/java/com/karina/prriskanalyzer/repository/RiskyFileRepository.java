
package com.karina.prriskanalyzer.repository;

import com.karina.prriskanalyzer.entity.RiskyFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RiskyFileRepository
        extends JpaRepository<RiskyFile, Long> {

    Optional<RiskyFile> findByRepositoryNameAndFileName(
            String repositoryName,
            String fileName
    );

    List<RiskyFile> findByRepositoryName(
            String repositoryName
    );

    List<RiskyFile> findAllByOrderByTotalFindingsDesc();
}