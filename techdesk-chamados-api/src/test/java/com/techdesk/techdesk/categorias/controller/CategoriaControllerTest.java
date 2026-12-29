package com.techdesk.techdesk.categorias.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.techdesk.techdesk.categorias.entity.Categoria;
import com.techdesk.techdesk.categorias.repository.CategoriaRepository;
import com.techdesk.techdesk.security.service.TokenService;
import com.techdesk.techdesk.usuarios.entity.UserRole;
import com.techdesk.techdesk.usuarios.entity.Usuario;
import com.techdesk.techdesk.usuarios.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoriaControllerTest {

	private static final String NOME_LONGO = "a".repeat(256);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CategoriaRepository categoriaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private TokenService tokenService;

	private String token;
	private Long redeId;

	@BeforeEach
	void prepararDados() {
		token = tokenService.generateToken(usuarioRepository.save(new Usuario("maria", "hash", UserRole.USER)));
		redeId = categoriaRepository.save(new Categoria(null, "Rede", null)).getId();
		categoriaRepository.save(new Categoria(null, "Hardware", null));
	}

	@Test
	@DisplayName("Deve responder 409 quando o PATCH usa o nome de outra categoria")
	void deveResponder409QuandoNomeDeOutraCategoria() throws Exception {
		enviarNome(patch("/api/categoria/{id}", redeId), "Hardware")
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.detail").value("Já existe uma categoria com o nome: Hardware"));
	}

	@Test
	@DisplayName("Deve aceitar o PATCH com o próprio nome da categoria")
	void deveAceitarPatchComProprioNome() throws Exception {
		enviarNome(patch("/api/categoria/{id}", redeId), "Rede")
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.nome").value("Rede"));
	}

	@Test
	@DisplayName("Deve responder 400 com o nome do campo quando o POST recebe nome acima de 255 caracteres")
	void deveResponder400QuandoPostRecebeNomeLongo() throws Exception {
		esperarNomeLongo(enviarNome(post("/api/categoria"), NOME_LONGO));
	}

	@Test
	@DisplayName("Deve responder 400 com o nome do campo quando o PATCH recebe nome acima de 255 caracteres")
	void deveResponder400QuandoPatchRecebeNomeLongo() throws Exception {
		esperarNomeLongo(enviarNome(patch("/api/categoria/{id}", redeId), NOME_LONGO));
	}

	private void esperarNomeLongo(ResultActions resposta) throws Exception {
		resposta.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.detail").value("nome: deve ter no máximo 255 caracteres"));
	}

	private ResultActions enviarNome(MockHttpServletRequestBuilder requisicao, String nome) throws Exception {
		return mockMvc.perform(requisicao
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome": "%s"}
						""".formatted(nome)));
	}
}
