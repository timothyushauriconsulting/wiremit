package com.wiremit.transfers.health;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private JdbcTemplate jdbc;

	@Test
	void reportsOkWhenTheDatabaseAnswers() throws Exception {
		when(jdbc.queryForObject("SELECT 1", Integer.class)).thenReturn(1);

		mockMvc.perform(get("/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("ok"));
	}

	@Test
	void reportsAnErrorWhenTheDatabaseCannotBeReached() throws Exception {
		when(jdbc.queryForObject("SELECT 1", Integer.class))
			.thenThrow(new DataRetrievalFailureException("database is down"));

		mockMvc.perform(get("/health"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.status").value("error"));
	}
}
