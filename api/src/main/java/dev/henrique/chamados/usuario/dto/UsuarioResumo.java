package dev.henrique.chamados.usuario.dto;

import dev.henrique.chamados.usuario.Usuario;

public record UsuarioResumo(Long id, String nome) {
    public static UsuarioResumo from(Usuario usuario) {
        return usuario == null ? null : new UsuarioResumo(usuario.getId(), usuario.getNome());
    }
}
