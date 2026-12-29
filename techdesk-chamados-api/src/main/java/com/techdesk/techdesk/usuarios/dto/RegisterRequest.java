package com.techdesk.techdesk.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank @Size(max = 100, message = "deve ter no máximo 100 caracteres") String login, 
		@NotBlank String senha) {

}
