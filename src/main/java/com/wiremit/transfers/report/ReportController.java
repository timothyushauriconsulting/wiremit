package com.wiremit.transfers.report;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// HTTP endpoints for the three queries in queries.sql.
@RestController
public class ReportController {

	private final ReportRepository reports;

	public ReportController(ReportRepository reports) {
		this.reports = reports;
	}

	// Pending transfers older than one hour, with names.
	@GetMapping("/reports/pending")
	public List<PendingTransferReport> pending() {
		return reports.pendingOlderThanOneHour();
	}

	// This month's amount and fee totals, highest amount first.
	@GetMapping("/reports/monthly-totals")
	public List<MonthlyTotalReport> monthlyTotals() {
		return reports.monthlyTotals();
	}

	// Customers who have never sent a transfer.
	@GetMapping("/reports/never-sent")
	public List<NeverSentReport> neverSent() {
		return reports.customersWhoNeverSent();
	}
}
