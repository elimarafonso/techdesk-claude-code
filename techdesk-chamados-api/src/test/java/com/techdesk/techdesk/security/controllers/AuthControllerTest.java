package com.techdesk.techdesk.security.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.techdesk.techdesk.usuarios.entity.UserRole;
import com.techdesk.techdesk.usuarios.entity.Usuario;
import com.techdesk.techdesk.usuarios.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

	private static final String LOGIN = "maria";
	private static final String SENHA = "senha-correta";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void salvarUsuario() {
		usuarioRepository.save(new Usuario(LOGIN, passwordEncoder.encode(SENHA), UserRole.USER));
	}

	@Test
	@DisplayName("Deve responder 401 com ProblemDetail quando a senha está errada")
	void deveResponder401QuandoSenhaErrada() throws Exception {
		fazerLogin(LOGIN, "senha-errada")
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.title").value("Credenciais inválidas"))
				.andExpect(jsonPath("$.detail").value("Login ou senha inválidos."));
	}

	@Test
	@DisplayName("Deve dar a mesma resposta para usuário inexistente e senha errada")
	void deveDarMesmaRespostaQuandoUsuarioNaoExiste() throws Exception {
		String corpoSenhaErrada = corpoDoLoginRecusado(LOGIN, "senha-errada");
		String corpoUsuarioInexistente = corpoDoLoginRecusado("nao-existe", "senha-errada");

		assertEquals(corpoSenhaErrada, corpoUsuarioInexistente);
	}

	@Test
	@DisplayName("Deve responder 200 com token quando a senha está certa")
	void deveResponder200QuandoSenhaCerta() throws Exception {
		fazerLogin(LOGIN, SENHA)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty());
	}

	@Test
	@DisplayName("Deve responder 409 quando o login já está cadastrado")
	void deveResponder409QuandoLoginJaCadastrado() throws Exception {
		fazerCadastro(LOGIN, "outra-senha")
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.detail").value("Já existe um usuário com o login: maria"));
	}

	@Test
	@DisplayName("Deve responder 400 com o nome do campo quando o login passa de 100 caracteres")
	void deveResponder400QuandoLoginLongo() throws Exception {
		fazerCadastro("a".repeat(101), SENHA)
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.detail").value("login: deve ter no máximo 100 caracteres"));
	}

	@Test
	@DisplayName("Deve responder 400 quando a senha passa de 72 bytes, mesmo com menos de 72 caracteres")
	void deveResponder400QuandoSenhaLonga() throws Exception {
		// "ã" ocupa 2 bytes em UTF-8: 37 caracteres, 74 bytes.
		fazerCadastro("joao", "ã".repeat(37))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.detail").value("senha: deve ter no máximo 72 bytes"));
	}

	private ResultActions fazerCadastro(String login, String senha) throws Exception {
		return mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"login": "%s", "senha": "%s"}
						""".formatted(login, senha)));
	}

	private String corpoDoLoginRecusado(String login, String senha) throws Exception {
		return fazerLogin(login, senha)
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
	}

	private ResultActions fazerLogin(String login, String senha) throws Exception {
		return mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"login": "%s", "senha": "%s"}
						""".formatted(login, senha)));
	}
}
