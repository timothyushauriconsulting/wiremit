package com.wiremit.transfers.transfer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.wiremit.transfers.api.ApiException;
import com.wiremit.transfers.api.ApiExceptionHandler;

@WebMvcTest(TransferController.class)
@Import(ApiExceptionHandler.class)
class TransferControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TransferService transferService;

	@Test
	void rejectsAnAmountBelowTheMinimum() throws Exception {
		mockMvc.perform(post("/transfers")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"customerId":1,"recipientId":1,"amount":5}
					"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Amount must be between 10 and 1000 USD"));
	}

	@Test
	void returnsNotFoundWhenTheTransferDoesNotExist() throws Exception {
		when(transferService.get(99L)).thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Transfer not found"));

		mockMvc.perform(get("/transfers/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Transfer not found"));
	}

	@Test
	void createsAPendingTransfer() throws Exception {
		when(transferService.create(any())).thenReturn(new Transfer(
			12L,
			1L,
			1L,
			new BigDecimal("100.00"),
			new BigDecimal("3.00"),
			new BigDecimal("103.00"),
			TransferStatus.PENDING,
			OffsetDateTime.parse("2026-12-10T10:15:30Z")
		));

		mockMvc.perform(post("/transfers")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"customerId":1,"recipientId":1,"amount":100.00}
					"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.status").value("PENDING"))
			.andExpect(jsonPath("$.fee").value(3.00))
			.andExpect(jsonPath("$.total").value(103.00));
	}
}
