package com.wiremit.transfers.transfer;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

// The JSON body for creating a transfer, with the amount limits checked.
public record CreateTransferRequest(
	@NotNull(message = "customerId is required")
	Long customerId,

	@NotNull(message = "recipientId is required")
	Long recipientId,

	@NotNull(message = "amount is required")
	@DecimalMin(value = "10.00", message = "Amount must be between 10 and 1000 USD")
	@DecimalMax(value = "1000.00", message = "Amount must be between 10 and 1000 USD")
	BigDecimal amount
) {
}
