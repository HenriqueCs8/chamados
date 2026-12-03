package dev.henrique.chamados.comentario.dto;

import java.time.Instant;

import dev.henrique.chamados.usuario.dto.UsuarioResumo;

public record ComentarioResponse(Long id, UsuarioResumo autor, String texto, Instant criadoEm) {
}
