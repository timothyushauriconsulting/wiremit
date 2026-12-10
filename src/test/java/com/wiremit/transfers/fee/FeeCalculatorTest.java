package com.wiremit.transfers.fee;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class FeeCalculatorTest {

	private final FeeCalculator calculator = new FeeCalculator();

	@Test
	void chargesTheMinimumFeeForTenDollars() {
		assertEquals(new BigDecimal("2.00"), calculator.calculateFee(new BigDecimal("10.00")));
	}

	@Test
	void chargesTheMinimumFeeForFiftyDollars() {
		assertEquals(new BigDecimal("2.00"), calculator.calculateFee(new BigDecimal("50.00")));
	}

	@Test
	void roundsTheBoundaryAmountDownToTheMinimum() {
		assertEquals(new BigDecimal("2.00"), calculator.calculateFee(new BigDecimal("66.67")));
	}

	@Test
	void chargesThreePercentForOneHundredDollars() {
		assertEquals(new BigDecimal("3.00"), calculator.calculateFee(new BigDecimal("100.00")));
	}

	@Test
	void chargesThreePercentForOneThousandDollars() {
		assertEquals(new BigDecimal("30.00"), calculator.calculateFee(new BigDecimal("1000.00")));
	}
}
