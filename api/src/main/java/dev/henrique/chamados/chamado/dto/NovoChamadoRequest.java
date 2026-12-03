package dev.henrique.chamados.chamado.dto;

import dev.henrique.chamados.chamado.Prioridade;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NovoChamadoRequest(
        @NotBlank @Size(min = 5, max = 120, message = "o título deve ter entre 5 e 120 caracteres") String titulo,
        @NotBlank @Size(min = 10, max = 4000, message = "a descrição deve ter entre 10 e 4000 caracteres")
        String descricao,
        @NotNull(message = "escolha a prioridade") Prioridade prioridade) {
}
