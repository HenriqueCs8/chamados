package dev.henrique.chamados.auth;

import dev.henrique.chamados.usuario.Perfil;

import org.springframework.security.oauth2.jwt.Jwt;

public record UsuarioLogado(Long id, Perfil perfil) {
    public static final String CLAIM_PERFIL = "perfil";

    public static UsuarioLogado de(Jwt jwt) {
        return new UsuarioLogado(Long.valueOf(jwt.getSubject()), Perfil.valueOf(jwt.getClaimAsString(CLAIM_PERFIL)));
    }

    public boolean ehAtendente() {
        return perfil == Perfil.ATENDENTE;
    }
}
