package dev.henrique.chamados.chamado.dto;

import dev.henrique.chamados.chamado.Prioridade;

import jakarta.validation.constraints.NotNull;

public record PrioridadeRequest(@NotNull(message = "escolha a prioridade") Prioridade prioridade) {
}
