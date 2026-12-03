package dev.henrique.chamados.chamado.dto;

import java.time.Instant;

import dev.henrique.chamados.chamado.Prioridade;
import dev.henrique.chamados.chamado.StatusChamado;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

public record ChamadoResumo(Long id, String titulo, Prioridade prioridade, StatusChamado status,
        UsuarioResumo solicitante, UsuarioResumo responsavel, Instant criadoEm, Instant atualizadoEm) {
}
