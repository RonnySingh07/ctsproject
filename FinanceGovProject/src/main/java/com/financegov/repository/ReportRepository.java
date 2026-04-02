// ⭐ FULLY UPDATED ReportRepository.java

package com.financegov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.financegov.model.Report;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    // Find all reports by scope (case-insensitive)
    List<Report> findByScopeIgnoreCase(String scope);

    // Find by exact scope (optional)
    List<Report> findByScope(String scope);
}