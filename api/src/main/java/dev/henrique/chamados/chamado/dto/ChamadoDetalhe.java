package dev.henrique.chamados.chamado.dto;

import java.time.Instant;
import java.util.List;

import dev.henrique.chamados.chamado.Acao;
import dev.henrique.chamados.chamado.Prioridade;
import dev.henrique.chamados.chamado.StatusChamado;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

public record ChamadoDetalhe(Long id, String titulo, String descricao, Prioridade prioridade, StatusChamado status,
        UsuarioResumo solicitante, UsuarioResumo responsavel, Instant criadoEm, Instant atualizadoEm,
        Instant resolvidoEm, List<Acao> acoesPermitidas) {
}
