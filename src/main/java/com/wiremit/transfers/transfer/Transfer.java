package com.wiremit.transfers.transfer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// One saved transfer returned by the API.
public record Transfer(
	long id,
	long customerId,
	long recipientId,
	BigDecimal amount,
	BigDecimal fee,
	BigDecimal total,
	TransferStatus status,
	OffsetDateTime createdAt
) {
}
