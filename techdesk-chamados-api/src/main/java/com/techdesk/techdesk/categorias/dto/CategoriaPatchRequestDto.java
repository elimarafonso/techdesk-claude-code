package com.techdesk.techdesk.categorias.dto;

import jakarta.validation.constraints.Size;

public record CategoriaPatchRequestDto (
		@Size(max = 255, message = "deve ter no máximo 255 caracteres") String nome){
	
}
