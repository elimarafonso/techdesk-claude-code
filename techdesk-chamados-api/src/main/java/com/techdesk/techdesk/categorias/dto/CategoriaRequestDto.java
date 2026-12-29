package com.techdesk.techdesk.categorias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDto(
		@NotBlank(message = "nome é obrigatório") @Size(max = 255, message = "deve ter no máximo 255 caracteres") String nome
){}
