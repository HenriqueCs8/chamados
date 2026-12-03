package dev.henrique.chamados.usuario;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.henrique.chamados.shared.exception.EmailJaCadastradoException;
import dev.henrique.chamados.shared.exception.SenhaInvalidaException;
import dev.henrique.chamados.shared.exception.UsuarioNaoEncontradoException;
import dev.henrique.chamados.shared.validation.Senha;
import dev.henrique.chamados.usuario.dto.CadastroRequest;
import dev.henrique.chamados.usuario.dto.UsuarioResponse;
import dev.henrique.chamados.usuario.dto.UsuarioResumo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroRequest request) {
        if (!Senha.cabeNoBcrypt(request.senha())) {
            throw new SenhaInvalidaException();
        }
        String email = request.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new EmailJaCadastradoException();
        }
        Usuario usuario = new Usuario(request.nome().trim(), email, passwordEncoder.encode(request.senha()),
                Perfil.SOLICITANTE);
        return UsuarioResponse.from(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return usuarios.findById(id).map(UsuarioResponse::from).orElseThrow(UsuarioNaoEncontradoException::new);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResumo> atendentes() {
        return usuarios.findByPerfilOrderByNomeAsc(Perfil.ATENDENTE).stream().map(UsuarioResumo::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, UsuarioResumo> resumos(Collection<Long> ids) {
        List<Long> distintos = ids.stream().filter(Objects::nonNull).distinct().toList();
        return usuarios.findAllById(distintos).stream()
                .map(UsuarioResumo::from)
                .collect(Collectors.toMap(UsuarioResumo::id, Function.identity()));
    }
}
