package com.techdesk.techdesk.status.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techdesk.techdesk.status.dto.StatusResponseDTO;

@RestController
@RequestMapping("/api/status")
public class StatusController {

	private final String aplicacao;

	StatusController(@Value("${spring.application.name}") String aplicacao) {
		this.aplicacao = aplicacao;
	}

	// Rota pública: indica só que a API responde, sem verificar o banco.
	@GetMapping
	public StatusResponseDTO status() {
		return new StatusResponseDTO("UP", aplicacao);
	}
}
