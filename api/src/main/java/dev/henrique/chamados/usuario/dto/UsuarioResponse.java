package dev.henrique.chamados.usuario.dto;

import dev.henrique.chamados.usuario.Perfil;
import dev.henrique.chamados.usuario.Usuario;

public record UsuarioResponse(Long id, String nome, String email, Perfil perfil) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil());
    }
}
