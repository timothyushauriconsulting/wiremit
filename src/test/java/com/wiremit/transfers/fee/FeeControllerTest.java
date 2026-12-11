package com.wiremit.transfers.fee;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FeeController.class)
@Import(FeeCalculator.class)
class FeeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void chargesTheMinimumForFiftyDollars() throws Exception {
		mockMvc.perform(get("/fee").param("amount", "50.00"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fee").value(2.00));
	}

	@Test
	void chargesThreePercentForOneHundredDollars() throws Exception {
		mockMvc.perform(get("/fee").param("amount", "100.00"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fee").value(3.00));
	}
}
