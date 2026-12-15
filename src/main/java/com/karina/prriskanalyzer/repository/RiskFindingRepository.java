package com.karina.prriskanalyzer.repository;

import com.karina.prriskanalyzer.entity.RiskFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RiskFindingRepository extends JpaRepository<RiskFinding, Long> {
}