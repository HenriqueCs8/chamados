package dev.henrique.chamados.usuario;

import java.net.URI;
import java.util.List;

import dev.henrique.chamados.auth.UsuarioLogado;
import dev.henrique.chamados.usuario.dto.CadastroRequest;
import dev.henrique.chamados.usuario.dto.UsuarioResponse;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody CadastroRequest request) {
        UsuarioResponse usuario = usuarioService.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/v1/usuarios/me")).body(usuario);
    }

    @GetMapping("/me")
    public UsuarioResponse eu(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.buscar(UsuarioLogado.de(jwt).id());
    }

    @GetMapping("/atendentes")
    public List<UsuarioResumo> atendentes() {
        return usuarioService.atendentes();
    }
}
