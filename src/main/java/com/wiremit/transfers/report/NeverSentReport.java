package com.wiremit.transfers.report;

// A customer who has no transfer rows.
public record NeverSentReport(
	long customerId,
	String customerName,
	String email
) {
}
