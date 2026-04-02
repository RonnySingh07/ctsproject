// ⭐ FULLY UPDATED ReportingService.java

package com.financegov.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.financegov.model.Report;
import com.financegov.repository.ComplianceRecordRepository;
import com.financegov.repository.FinancialProgramRepository;
import com.financegov.repository.ReportRepository;
import com.financegov.repository.SubsidyRepository;
import com.financegov.repository.TaxRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportingServiceImpl implements ReportingService {

	private ReportRepository reportRepository;
	private FinancialProgramRepository programRepository;
	private SubsidyRepository subsidyRepository;
	private TaxRepository taxRepository;
	private ComplianceRecordRepository complianceRepository;

	// ⭐ NEW: Auto-generate report using data from all modules
	public Report generateReport(String scope) {

		Report report = new Report();
		report.setScope(scope);
		report.setGeneratedDate(LocalDateTime.now());

		switch (scope) {

		case "PROGRAM" -> {
			report.setModuleName("Program Overview");
			long approvedPrograms = programRepository.findAll().stream()
					.filter(p -> p.getStatus().name().equals("ACTIVE")).count();
			report.setApproved((int) approvedPrograms);

			// Remove unnecessary fields
			report.setTotalApplied(null);
			report.setRejected(null);
			report.setTotalBudget(null);
			report.setBudgetUsed(null);
			report.setRemainingBudget(null);
		}

		case "SUBSIDY" -> {
			report.setModuleName("Subsidy Overview");

			long approved = subsidyRepository.findAll().stream().filter(s -> s.getStatus().name().equals("GRANTED"))
					.count();

			report.setApproved((int) approved);

			report.setTotalApplied(null);
			report.setRejected(null);
			report.setTotalBudget(null);
			report.setBudgetUsed(null);
			report.setRemainingBudget(null);
		}

		case "TAX" -> {
			report.setModuleName("Tax Overview");
			long approvedTaxes = taxRepository.findAll().stream().filter(t -> t.getStatus().name().equals("PAID"))
					.count();
			report.setApproved((int) approvedTaxes);

			report.setTotalApplied(null);
			report.setRejected(null);
			report.setTotalBudget(null);
			report.setBudgetUsed(null);
			report.setRemainingBudget(null);
		}

		case "COMPLIANCE" -> {
			report.setModuleName("Compliance Overview");

			long passCount = complianceRepository.findAll().stream().filter(c -> c.getResult().name().equals("PASS"))
					.count();

			report.setApproved((int) passCount);

			report.setTotalApplied(null);
			report.setRejected(null);
			report.setTotalBudget(null);
			report.setBudgetUsed(null);
			report.setRemainingBudget(null);
		}
		}

		return reportRepository.save(report);
	}

	// SAVE (Manual)
	public Report saveCustomReport(Report report) {
		if (report.getTotalBudget() != null && report.getBudgetUsed() != null) {
			report.setRemainingBudget(report.getTotalBudget() - report.getBudgetUsed());
		}
		report.setGeneratedDate(LocalDateTime.now());
		return reportRepository.save(report);
	}

	// GET BY ID
	public Optional<Report> getById(Long id) {
		return reportRepository.findById(id);
	}

	// ⭐ NEW — Get reports by SCOPE
	public List<Report> getReportsByScope(String scope) {
		return reportRepository.findByScopeIgnoreCase(scope);
	}

	// ALL REPORTS
	public List<Report> getAllReports() {
		return reportRepository.findAll();
	}

	// SUMMARY (Grouped)
	public Map<String, List<Report>> getSummaryReports() {
		Map<String, List<Report>> summary = new HashMap<>();
		summary.put("programReports", reportRepository.findByScopeIgnoreCase("PROGRAM"));
		summary.put("subsidyReports", reportRepository.findByScopeIgnoreCase("SUBSIDY"));
		summary.put("taxReports", reportRepository.findByScopeIgnoreCase("TAX"));
		summary.put("complianceReports", reportRepository.findByScopeIgnoreCase("COMPLIANCE"));
		return summary;
	}
}