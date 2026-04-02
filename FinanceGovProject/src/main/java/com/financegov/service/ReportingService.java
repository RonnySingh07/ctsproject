package com.financegov.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.financegov.model.Report;

public interface ReportingService{

    // Auto-generate report using data from all modules
    Report generateReport(String scope);

    // Save a custom/manual report
    Report saveCustomReport(Report report);

    // Get report by ID
    Optional<Report> getById(Long id);

    // Get reports by scope
    List<Report> getReportsByScope(String scope);

    // Get all reports
    List<Report> getAllReports();

    // Get grouped summary reports
    Map<String, List<Report>> getSummaryReports();
}
