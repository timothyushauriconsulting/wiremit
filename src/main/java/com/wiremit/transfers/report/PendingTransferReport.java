package com.wiremit.transfers.report;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// One pending transfer older than an hour, with the customer and recipient names.
public record PendingTransferReport(
	long transferId,
	String customerName,
	String recipientName,
	BigDecimal amount,
	OffsetDateTime createdAt
) {
}
