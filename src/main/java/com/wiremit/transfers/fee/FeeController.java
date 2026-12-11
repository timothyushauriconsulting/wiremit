package com.wiremit.transfers.fee;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Lets the page check a fee without saving a transfer.
@RestController
public class FeeController {

	private final FeeCalculator fees;

	public FeeController(FeeCalculator fees) {
		this.fees = fees;
	}

	// Returns the amount and the fee for it.
	@GetMapping("/fee")
	public Map<String, BigDecimal> fee(@RequestParam BigDecimal amount) {
		return Map.of("amount", amount, "fee", fees.calculateFee(amount));
	}
}
