package com.wiremit.transfers.transfer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.wiremit.transfers.api.ApiException;
import com.wiremit.transfers.fee.FeeCalculator;

// Checks the business rules, calculates the fee, and asks the repository to save or read rows.
@Service
public class TransferService {

	private final TransferRepository repository;
	private final FeeCalculator feeCalculator;

	public TransferService(TransferRepository repository, FeeCalculator feeCalculator) {
		this.repository = repository;
		this.feeCalculator = feeCalculator;
	}

	// Rejects a bad customer, recipient, or amount, then saves a pending transfer.
	public Transfer create(CreateTransferRequest request) {
		BigDecimal amount = money(request.amount());
		if (!repository.customerExists(request.customerId())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Customer not found");
		}
		if (!repository.recipientBelongsToCustomer(request.recipientId(), request.customerId())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Recipient does not belong to this customer");
		}
		BigDecimal fee = feeCalculator.calculateFee(amount);
		BigDecimal total = amount.add(fee);
		return repository.insert(request.customerId(), request.recipientId(), amount, fee, total);
	}

	// Loads one transfer or throws 404.
	public Transfer get(long id) {
		return repository.findById(id)
			.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transfer not found"));
	}

	// Cancels a pending transfer, or throws 404 or 409.
	public Transfer cancel(long id) {
		return repository.cancelIfPending(id).orElseGet(() -> {
			if (repository.findById(id).isEmpty()) {
				throw new ApiException(HttpStatus.NOT_FOUND, "Transfer not found");
			}
			throw new ApiException(HttpStatus.CONFLICT, "Only a PENDING transfer can be cancelled");
		});
	}

	// Lists a customer's transfers, optionally filtered by status.
	public List<Transfer> listForCustomer(long customerId, String status) {
		if (!repository.customerExists(customerId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Customer not found");
		}
		return repository.findByCustomer(customerId, parseStatus(status));
	}

	// Turns the status query into an enum, or rejects an unknown value.
	private static TransferStatus parseStatus(String status) {
		if (status == null || status.isBlank()) {
			return null;
		}
		try {
			return TransferStatus.valueOf(status);
		}
		catch (IllegalArgumentException exception) {
			throw new ApiException(
				HttpStatus.BAD_REQUEST,
				"Status must be PENDING, PAID, FAILED, or CANCELLED"
			);
		}
	}

	// Keeps the amount at two decimal places.
	private static BigDecimal money(BigDecimal amount) {
		if (amount.stripTrailingZeros().scale() > 2) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Amount must have at most 2 decimal places");
		}
		return amount.setScale(2, RoundingMode.UNNECESSARY);
	}
}
