package dev.henrique.chamados.auth;

import java.time.Instant;
import java.util.Optional;

import dev.henrique.chamados.config.JwtConfig;
import dev.henrique.chamados.config.JwtProperties;
import dev.henrique.chamados.shared.exception.CredenciaisInvalidasException;
import dev.henrique.chamados.shared.validation.Senha;
import dev.henrique.chamados.usuario.Usuario;
import dev.henrique.chamados.usuario.UsuarioRepository;
import dev.henrique.chamados.usuario.dto.UsuarioResponse;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties propriedades;
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
            JwtProperties propriedades) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.propriedades = propriedades;
        this.hashFicticio = passwordEncoder.encode("hash-so-para-gastar-o-mesmo-tempo");
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        if (!Senha.cabeNoBcrypt(request.senha())) {
            throw new CredenciaisInvalidasException();
        }
        Optional<Usuario> usuario = usuarios.findByEmail(request.email().trim().toLowerCase());

        // compara com um hash qualquer mesmo sem usuário, assim a resposta leva o mesmo tempo
        String hash = usuario.map(Usuario::getSenhaHash).orElse(hashFicticio);
        boolean senhaConfere = passwordEncoder.matches(request.senha(), hash);

        if (usuario.isEmpty() || !senhaConfere) {
            throw new CredenciaisInvalidasException();
        }
        return gerarToken(usuario.get());
    }

    private TokenResponse gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.EMISSOR)
                .subject(usuario.getId().toString())
                .claim("nome", usuario.getNome())
                .claim(UsuarioLogado.CLAIM_PERFIL, usuario.getPerfil().name())
                .issuedAt(agora)
                .expiresAt(agora.plus(propriedades.expiracao()))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", propriedades.expiracao().toSeconds(), UsuarioResponse.from(usuario));
    }
}
