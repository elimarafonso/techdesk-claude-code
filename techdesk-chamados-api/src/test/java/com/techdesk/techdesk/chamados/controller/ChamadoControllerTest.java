package com.techdesk.techdesk.chamados.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import com.techdesk.techdesk.chamados.entity.Chamado;
import com.techdesk.techdesk.chamados.entity.StatusChamado;
import com.techdesk.techdesk.chamados.repository.ChamadoRepository;
import com.techdesk.techdesk.security.service.TokenService;
import com.techdesk.techdesk.usuarios.entity.UserRole;
import com.techdesk.techdesk.usuarios.entity.Usuario;
import com.techdesk.techdesk.usuarios.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ChamadoControllerTest {

	private static final String TEXTO_NO_LIMITE = "a".repeat(100);
	private static final String TEXTO_LONGO = "a".repeat(101);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ChamadoRepository chamadoRepository;

	@Autowired
	private CategoriaRepository categoriaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private TokenService tokenService;

	private String token;
	private Long categoriaId;
	private Long chamadoId;

	@BeforeEach
	void prepararDados() {
		token = tokenService.generateToken(usuarioRepository.save(new Usuario("maria", "hash", UserRole.USER)));

		Categoria categoria = categoriaRepository.save(new Categoria(null, "Rede", null));
		categoriaId = categoria.getId();

		Chamado chamado = new Chamado(null, "Sem internet", "Cabo solto", categoria);
		chamado.setStatusChamado(StatusChamado.ABERTO);
		chamadoId = chamadoRepository.save(chamado).getId();
	}

	@Test
	@DisplayName("Deve responder 400 com os valores aceitos quando o status não existe")
	void deveResponder400QuandoStatusNaoExiste() throws Exception {
		esperarStatusInvalido(chamar(patch("/api/chamado/{id}/status", chamadoId).param("status", "CANCELADO")));
	}

	@Test
	@DisplayName("Deve responder 400 com os valores aceitos quando o PATCH de chamado recebe status inexistente")
	void deveResponder400QuandoPatchRecebeStatusInexistente() throws Exception {
		esperarStatusInvalido(enviarJson(patch("/api/chamado/{id}", chamadoId), """
				{"status": "CANCELADO"}
				"""));
	}

	@Test
	@DisplayName("Deve responder 400 quando o id não é numérico")
	void deveResponder400QuandoIdNaoNumerico() throws Exception {
		esperarErro400(chamar(get("/api/chamado/abc")))
				.andExpect(jsonPath("$.detail").value(containsString("'id'")));
		esperarErro400(chamar(delete("/api/chamado").param("ids", "abc")))
				.andExpect(jsonPath("$.detail").value(containsString("'ids'")));
	}

	@Test
	@DisplayName("Deve responder 400 com o nome do campo quando o título passa de 100 caracteres")
	void deveResponder400QuandoTituloLongo() throws Exception {
		esperarErro400(enviarJson(post("/api/chamado"), chamadoJson(TEXTO_LONGO, "Cabo solto")))
				.andExpect(jsonPath("$.detail").value("titulo: deve ter no máximo 100 caracteres"));
	}

	@Test
	@DisplayName("Deve responder 400 com o nome do campo quando a descrição passa de 100 caracteres")
	void deveResponder400QuandoDescricaoLonga() throws Exception {
		esperarErro400(enviarJson(post("/api/chamado"), chamadoJson("Sem internet", TEXTO_LONGO)))
				.andExpect(jsonPath("$.detail").value("descricao: deve ter no máximo 100 caracteres"));
	}

	@Test
	@DisplayName("Deve responder 201 quando título e descrição têm exatamente 100 caracteres")
	void deveResponder201QuandoTextoNoLimite() throws Exception {
		enviarJson(post("/api/chamado"), chamadoJson(TEXTO_NO_LIMITE, TEXTO_NO_LIMITE))
				.andExpect(status().isCreated());
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = { "titulo", "descricao" })
	@DisplayName("Deve responder 400 com o nome do campo quando o PATCH recebe texto acima de 100 caracteres")
	void deveResponder400QuandoPatchRecebeTextoLongo(String campo) throws Exception {
		esperarErro400(enviarJson(patch("/api/chamado/{id}", chamadoId), """
				{"%s": "%s"}
				""".formatted(campo, TEXTO_LONGO)))
				.andExpect(jsonPath("$.detail").value(campo + ": deve ter no máximo 100 caracteres"));
	}

	@Test
	@DisplayName("Deve responder 404 com o id do chamado quando o PATCH recebe chamado inexistente")
	void deveResponder404ComIdQuandoPatchRecebeChamadoInexistente() throws Exception {
		enviarJson(patch("/api/chamado/{id}", 999999), """
				{"titulo": "Novo título"}
				""")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Chamado não encontrada com id: 999999"));
	}

	@Test
	@DisplayName("Deve responder 404 com o nome da categoria quando o PATCH recebe categoria inexistente")
	void deveResponder404ComNomeQuandoPatchRecebeCategoriaInexistente() throws Exception {
		enviarJson(patch("/api/chamado/{id}", chamadoId), """
				{"categoriaNome": "Impressoras"}
				""")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Categoria não encontrada com nome: Impressoras"))
				.andExpect(jsonPath("$.categoriaId").doesNotExist());
	}

	@Test
	@DisplayName("Deve responder 400 com posição e campo, sem salvar nada, quando um item do lote é longo demais")
	void deveResponder400QuandoItemDoLoteLongo() throws Exception {
		long antes = chamadoRepository.count();

		esperarErro400(enviarLote(chamadoJson("Sem internet", "Cabo solto"), chamadoJson(TEXTO_LONGO, "Cabo solto")))
				.andExpect(jsonPath("$.detail").value("[1].titulo: deve ter no máximo 100 caracteres"));

		assertEquals(antes, chamadoRepository.count());
	}

	@Test
	@DisplayName("Deve responder 400 quando um item do lote não tem categoria")
	void deveResponder400QuandoItemDoLoteSemCategoria() throws Exception {
		esperarErro400(enviarLote("""
				{"titulo": "Sem internet", "descricao": "Cabo solto"}
				"""))
				.andExpect(jsonPath("$.detail").value(containsString("[0].categoriaId: ")));
	}

	@Test
	@DisplayName("Deve responder 400 quando um item do lote é nulo")
	void deveResponder400QuandoItemDoLoteNulo() throws Exception {
		esperarErro400(enviarLote(chamadoJson("Sem internet", "Cabo solto"), "null"))
				.andExpect(jsonPath("$.detail").value(containsString("[1]: ")));
	}

	@Test
	@DisplayName("Deve responder 201 quando o lote é válido")
	void deveResponder201QuandoLoteValido() throws Exception {
		enviarLote(chamadoJson("Sem internet", "Cabo solto"), chamadoJson("Sem rede", "Roteador desligado"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.length()").value(2));
	}

	private void esperarStatusInvalido(ResultActions resposta) throws Exception {
		esperarErro400(resposta)
				.andExpect(jsonPath("$.detail").value(containsString("CANCELADO")))
				.andExpect(jsonPath("$.detail").value(containsString("ABERTO, EM_ANDAMENTO, RESOLVIDO, FECHADO")))
				.andExpect(jsonPath("$.valoresAceitos",
						contains("ABERTO", "EM_ANDAMENTO", "RESOLVIDO", "FECHADO")));
	}

	private ResultActions esperarErro400(ResultActions resposta) throws Exception {
		return resposta
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400));
	}

	private String chamadoJson(String titulo, String descricao) {
		return """
				{"titulo": "%s", "descricao": "%s", "categoriaId": %d}
				""".formatted(titulo, descricao, categoriaId);
	}

	private ResultActions enviarLote(String... itens) throws Exception {
		return enviarJson(post("/api/chamado/lote"), "[" + String.join(",", itens) + "]");
	}

	private ResultActions enviarJson(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
		return chamar(requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private ResultActions chamar(MockHttpServletRequestBuilder requisicao) throws Exception {
		return mockMvc.perform(requisicao.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
	}
}
