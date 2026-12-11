package com.wiremit.transfers.report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// Runs the three report queries from queries.sql.
@Repository
public class ReportRepository {

	private final JdbcClient jdbc;

	public ReportRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	// Pending transfers created more than one hour ago.
	public List<PendingTransferReport> pendingOlderThanOneHour() {
		return jdbc.sql("""
				SELECT
				    t.id AS transfer_id,
				    c.full_name AS customer_name,
				    r.full_name AS recipient_name,
				    t.amount,
				    t.created_at
				FROM transfers AS t
				JOIN customers AS c ON c.id = t.customer_id
				JOIN recipients AS r ON r.id = t.recipient_id
				WHERE t.status = 'PENDING'
				  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
				ORDER BY t.created_at
				""")
			.query(this::mapPending)
			.list();
	}

	// Sums amount and fees per customer for the current month.
	public List<MonthlyTotalReport> monthlyTotals() {
		return jdbc.sql("""
				SELECT
				    c.id AS customer_id,
				    c.full_name AS customer_name,
				    SUM(t.amount) AS total_amount,
				    SUM(t.fee) AS total_fees
				FROM transfers AS t
				JOIN customers AS c ON c.id = t.customer_id
				WHERE t.created_at >= date_trunc('month', CURRENT_TIMESTAMP)
				  AND t.created_at < date_trunc('month', CURRENT_TIMESTAMP) + INTERVAL '1 month'
				GROUP BY c.id, c.full_name
				ORDER BY total_amount DESC, c.full_name
				""")
			.query(this::mapMonthly)
			.list();
	}

	// Customers with no rows in transfers.
	public List<NeverSentReport> customersWhoNeverSent() {
		return jdbc.sql("""
				SELECT c.id AS customer_id, c.full_name AS customer_name, c.email
				FROM customers AS c
				WHERE NOT EXISTS (
				    SELECT 1
				    FROM transfers AS t
				    WHERE t.customer_id = c.id
				)
				ORDER BY c.id
				""")
			.query(this::mapNeverSent)
			.list();
	}

	// Builds a pending-report row.
	private PendingTransferReport mapPending(ResultSet row, int rowNumber) throws SQLException {
		return new PendingTransferReport(
			row.getLong("transfer_id"),
			row.getString("customer_name"),
			row.getString("recipient_name"),
			row.getBigDecimal("amount"),
			row.getObject("created_at", OffsetDateTime.class)
		);
	}

	// Builds a monthly-total row.
	private MonthlyTotalReport mapMonthly(ResultSet row, int rowNumber) throws SQLException {
		return new MonthlyTotalReport(
			row.getLong("customer_id"),
			row.getString("customer_name"),
			row.getBigDecimal("total_amount"),
			row.getBigDecimal("total_fees")
		);
	}

	// Builds a customer who never sent.
	private NeverSentReport mapNeverSent(ResultSet row, int rowNumber) throws SQLException {
		return new NeverSentReport(
			row.getLong("customer_id"),
			row.getString("customer_name"),
			row.getString("email")
		);
	}
}
