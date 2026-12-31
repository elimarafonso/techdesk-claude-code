package com.techdesk.techdesk.status.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StatusControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("Deve responder 200 com o status em JSON quando não há token")
	void deveResponder200SemToken() throws Exception {
		mockMvc.perform(get("/api/status"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.aplicacao").value("techdesk-chamados-api"));
	}

	@Test
	@DisplayName("Deve responder 200 mesmo quando o token é inválido")
	void deveResponder200ComTokenInvalido() throws Exception {
		mockMvc.perform(get("/api/status").header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	@DisplayName("Deve continuar respondendo 403 no POST de status sem token")
	void deveResponder403NoPostSemToken() throws Exception {
		mockMvc.perform(post("/api/status")).andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Deve continuar respondendo 403 na listagem de chamados sem token")
	void deveResponder403EmChamadosSemToken() throws Exception {
		mockMvc.perform(get("/api/chamado")).andExpect(status().isForbidden());
	}
}
