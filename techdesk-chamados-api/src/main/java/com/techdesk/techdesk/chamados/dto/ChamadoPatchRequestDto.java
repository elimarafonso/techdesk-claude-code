package com.techdesk.techdesk.chamados.dto;

import jakarta.validation.constraints.Size;


public record ChamadoPatchRequestDto(

		@Size(max = 100, message = "deve ter no máximo 100 caracteres") String titulo, 
		@Size(max = 100, message = "deve ter no máximo 100 caracteres") String descricao, 
		String status, 
		String categoriaNome

) {
}
