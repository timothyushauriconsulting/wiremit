package com.wiremit.transfers.transfer;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

// HTTP endpoints for creating, reading, cancelling, and listing transfers.
@RestController
public class TransferController {

	private final TransferService transfers;

	public TransferController(TransferService transfers) {
		this.transfers = transfers;
	}

	// Saves a pending transfer and returns 201.
	@PostMapping("/transfers")
	public ResponseEntity<Transfer> create(@Valid @RequestBody CreateTransferRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(transfers.create(request));
	}

	// Returns one transfer, or 404 when the id is missing.
	@GetMapping("/transfers/{id}")
	public Transfer get(@PathVariable long id) {
		return transfers.get(id);
	}

	// Cancels a pending transfer, or 409 when it is not pending.
	@PatchMapping("/transfers/{id}/cancel")
	public Transfer cancel(@PathVariable long id) {
		return transfers.cancel(id);
	}

	// Lists one customer's transfers, newest first, with an optional status.
	@GetMapping("/customers/{id}/transfers")
	public List<Transfer> list(
		@PathVariable long id,
		@RequestParam(required = false) String status
	) {
		return transfers.listForCustomer(id, status);
	}
}
