package com.wiremit.transfers.report;

import java.math.BigDecimal;

// One customer's total amount and fees for the current month.
public record MonthlyTotalReport(
	long customerId,
	String customerName,
	BigDecimal totalAmount,
	BigDecimal totalFees
) {
}
