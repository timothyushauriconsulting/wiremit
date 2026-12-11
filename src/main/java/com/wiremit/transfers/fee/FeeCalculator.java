package com.wiremit.transfers.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

// Charges 3% of the amount, rounded to cents, with a minimum of USD 2.00.
@Component
public class FeeCalculator {

	private static final BigDecimal RATE = new BigDecimal("0.03");
	private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

	// Returns the fee for one amount.
	public BigDecimal calculateFee(BigDecimal amount) {
		BigDecimal percentageFee = amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
		if (percentageFee.compareTo(MINIMUM_FEE) < 0) {
			return MINIMUM_FEE;
		}
		return percentageFee;
	}
}
