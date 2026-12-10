package com.wiremit.transfers.transfer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
