package com.techdesk.techdesk.chamados.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


//record: forma enxuta do Java para uma classe imutável, ideal para DTOs.
//As anotações de validação (@NotBlank, @NotNull) são checadas automaticamente
//pelo Spring quando o DTO chega no Controller com @Valid.
public record ChamadoRequestDTO(
     @NotBlank @Size(max = 100, message = "deve ter no máximo 100 caracteres") String titulo,
     @NotBlank @Size(max = 100, message = "deve ter no máximo 100 caracteres") String descricao,
     @NotNull Long categoriaId
) {}