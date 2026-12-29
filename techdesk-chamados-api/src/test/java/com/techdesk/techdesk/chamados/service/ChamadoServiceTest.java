package com.techdesk.techdesk.chamados.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techdesk.techdesk.categorias.entity.Categoria;
import com.techdesk.techdesk.categorias.repository.CategoriaRepository;
import com.techdesk.techdesk.chamados.dto.ChamadoResponseDTO;
import com.techdesk.techdesk.chamados.entity.Chamado;
import com.techdesk.techdesk.chamados.entity.StatusChamado;
import com.techdesk.techdesk.chamados.repository.ChamadoRepository;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

	private static final LocalDateTime ABERTURA = LocalDateTime.of(2026, 1, 10, 9, 30);

	@InjectMocks
	private ChamadoService chamadoService;

	@Mock
	private ChamadoRepository chamadoRepository;

	@Mock
	private CategoriaRepository categoriaRepository;

	@Test
	@DisplayName("Deve listar todos os chamados convertidos, na ordem do repositório")
	void deveListarTodosOsChamados() {
		Categoria rede = new Categoria(1L, "Rede", null);
		Categoria hardware = new Categoria(2L, "Hardware", null);
		when(chamadoRepository.findAll()).thenReturn(List.of(
				chamado(2L, "Sem internet", StatusChamado.ABERTO, rede),
				chamado(1L, "Tela quebrada", StatusChamado.FECHADO, hardware)));

		assertEquals(List.of(
				new ChamadoResponseDTO(2L, "Sem internet", "Descrição", StatusChamado.ABERTO, "Rede", ABERTURA),
				new ChamadoResponseDTO(1L, "Tela quebrada", "Descrição", StatusChamado.FECHADO, "Hardware", ABERTURA)),
				chamadoService.listarTodos());
	}

	@Test
	@DisplayName("Deve retornar lista vazia quando não há chamados")
	void deveRetornarListaVaziaQuandoNaoHaChamados() {
		when(chamadoRepository.findAll()).thenReturn(List.of());

		assertTrue(chamadoService.listarTodos().isEmpty());
	}

	@Test
	@DisplayName("Deve manter na lista o chamado sem categoria, com o nome da categoria nulo")
	void deveManterNaListaChamadoSemCategoria() {
		when(chamadoRepository.findAll()).thenReturn(List.of(
				chamado(1L, "Sem internet", StatusChamado.ABERTO, new Categoria(1L, "Rede", null)),
				chamado(2L, "Tela quebrada", StatusChamado.ABERTO, null)));

		assertEquals(List.of(
				new ChamadoResponseDTO(1L, "Sem internet", "Descrição", StatusChamado.ABERTO, "Rede", ABERTURA),
				new ChamadoResponseDTO(2L, "Tela quebrada", "Descrição", StatusChamado.ABERTO, null, ABERTURA)),
				chamadoService.listarTodos());
	}

	private Chamado chamado(Long id, String titulo, StatusChamado status, Categoria categoria) {
		Chamado chamado = new Chamado(id, titulo, "Descrição", categoria);
		chamado.setStatusChamado(status);
		chamado.setDataAbertura(ABERTURA);
		return chamado;
	}
}
