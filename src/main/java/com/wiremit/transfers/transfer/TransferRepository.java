package com.wiremit.transfers.transfer;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// SQL for customers, recipients, and transfers.
@Repository
public class TransferRepository {

	private static final String TRANSFER_COLUMNS =
		"id, customer_id, recipient_id, amount, fee, total, status, created_at";

	private final JdbcClient jdbc;

	public TransferRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	// True when that customer id is in the database.
	public boolean customerExists(long customerId) {
		return jdbc.sql("SELECT 1 FROM customers WHERE id = :id")
			.param("id", customerId)
			.query(Integer.class)
			.optional()
			.isPresent();
	}

	// True when the recipient is owned by that customer.
	public boolean recipientBelongsToCustomer(long recipientId, long customerId) {
		return jdbc.sql("""
				SELECT 1 FROM recipients
				WHERE id = :recipientId AND customer_id = :customerId
				""")
			.param("recipientId", recipientId)
			.param("customerId", customerId)
			.query(Integer.class)
			.optional()
			.isPresent();
	}

	// Inserts a pending transfer and returns the saved row.
	public Transfer insert(long customerId, long recipientId, BigDecimal amount, BigDecimal fee, BigDecimal total) {
		return jdbc.sql("""
				INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status)
				VALUES (:customerId, :recipientId, :amount, :fee, :total, 'PENDING')
				RETURNING id, customer_id, recipient_id, amount, fee, total, status, created_at
				""")
			.param("customerId", customerId)
			.param("recipientId", recipientId)
			.param("amount", amount)
			.param("fee", fee)
			.param("total", total)
			.query(this::mapTransfer)
			.single();
	}

	// Loads one transfer by id.
	public Optional<Transfer> findById(long id) {
		return jdbc.sql("SELECT " + TRANSFER_COLUMNS + " FROM transfers WHERE id = :id")
			.param("id", id)
			.query(this::mapTransfer)
			.optional();
	}

	// Sets a pending transfer to CANCELLED and returns it.
	public Optional<Transfer> cancelIfPending(long id) {
		return jdbc.sql("""
				UPDATE transfers
				SET status = 'CANCELLED'
				WHERE id = :id AND status = 'PENDING'
				RETURNING id, customer_id, recipient_id, amount, fee, total, status, created_at
				""")
			.param("id", id)
			.query(this::mapTransfer)
			.optional();
	}

	// Lists a customer's transfers, newest first, with an optional status.
	public List<Transfer> findByCustomer(long customerId, TransferStatus status) {
		if (status == null) {
			return jdbc.sql("""
					SELECT id, customer_id, recipient_id, amount, fee, total, status, created_at
					FROM transfers
					WHERE customer_id = :customerId
					ORDER BY created_at DESC, id DESC
					""")
				.param("customerId", customerId)
				.query(this::mapTransfer)
				.list();
		}
		return jdbc.sql("""
				SELECT id, customer_id, recipient_id, amount, fee, total, status, created_at
				FROM transfers
				WHERE customer_id = :customerId AND status = :status
				ORDER BY created_at DESC, id DESC
				""")
			.param("customerId", customerId)
			.param("status", status.name())
			.query(this::mapTransfer)
			.list();
	}

	// Builds a Transfer from one SQL row.
	private Transfer mapTransfer(ResultSet row, int rowNumber) throws SQLException {
		return new Transfer(
			row.getLong("id"),
			row.getLong("customer_id"),
			row.getLong("recipient_id"),
			row.getBigDecimal("amount"),
			row.getBigDecimal("fee"),
			row.getBigDecimal("total"),
			TransferStatus.valueOf(row.getString("status")),
			row.getObject("created_at", OffsetDateTime.class)
		);
	}
}
