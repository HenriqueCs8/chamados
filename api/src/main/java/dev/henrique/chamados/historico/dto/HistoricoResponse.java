package dev.henrique.chamados.historico.dto;

import java.time.Instant;

import dev.henrique.chamados.historico.CampoHistorico;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

public record HistoricoResponse(Long id, UsuarioResumo autor, CampoHistorico campo, String valorAnterior,
        String valorNovo, Instant criadoEm) {
}
