package dev.henrique.chamados.auth;

import dev.henrique.chamados.usuario.dto.UsuarioResponse;

public record TokenResponse(String token, String tipo, long expiraEm, UsuarioResponse usuario) {
}
