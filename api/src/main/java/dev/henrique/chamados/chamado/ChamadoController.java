package dev.henrique.chamados.chamado;

import java.net.URI;
import java.util.List;

import dev.henrique.chamados.auth.UsuarioLogado;
import dev.henrique.chamados.chamado.dto.ChamadoDetalhe;
import dev.henrique.chamados.chamado.dto.ChamadoResumo;
import dev.henrique.chamados.chamado.dto.NovoChamadoRequest;
import dev.henrique.chamados.chamado.dto.PrioridadeRequest;
import dev.henrique.chamados.chamado.dto.ReabrirRequest;
import dev.henrique.chamados.chamado.dto.ResolverRequest;
import dev.henrique.chamados.comentario.dto.ComentarioRequest;
import dev.henrique.chamados.comentario.dto.ComentarioResponse;
import dev.henrique.chamados.historico.dto.HistoricoResponse;
import dev.henrique.chamados.shared.web.Pagina;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chamados")
public class ChamadoController {
    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @PostMapping
    public ResponseEntity<ChamadoDetalhe> abrir(@Valid @RequestBody NovoChamadoRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ChamadoDetalhe chamado = chamadoService.abrir(UsuarioLogado.de(jwt), request);
        return ResponseEntity.created(URI.create("/api/v1/chamados/" + chamado.id())).body(chamado);
    }

    @GetMapping
    public Pagina<ChamadoResumo> listar(@RequestParam(required = false) String busca,
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) Long responsavelId,
            @RequestParam(defaultValue = "false") boolean meus,
            @RequestParam(defaultValue = "PRIORIDADE") Ordenacao ordenacao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {
        FiltroChamados filtro = new FiltroChamados(busca, status, prioridade, responsavelId, meus, ordenacao);
        return chamadoService.listar(UsuarioLogado.de(jwt), filtro, page, size);
    }

    @GetMapping("/{id}")
    public ChamadoDetalhe detalhar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.detalhar(UsuarioLogado.de(jwt), id);
    }

    @PostMapping("/{id}/assumir")
    public ChamadoDetalhe assumir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.assumir(UsuarioLogado.de(jwt), id);
    }

    @PostMapping("/{id}/devolver")
    public ChamadoDetalhe devolver(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.devolver(UsuarioLogado.de(jwt), id);
    }

    @PostMapping("/{id}/resolver")
    public ChamadoDetalhe resolver(@PathVariable Long id, @Valid @RequestBody ResolverRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.resolver(UsuarioLogado.de(jwt), id, request.solucao());
    }

    @PostMapping("/{id}/reabrir")
    public ChamadoDetalhe reabrir(@PathVariable Long id, @Valid @RequestBody ReabrirRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.reabrir(UsuarioLogado.de(jwt), id, request.motivo());
    }

    @PatchMapping("/{id}/prioridade")
    public ChamadoDetalhe mudarPrioridade(@PathVariable Long id, @Valid @RequestBody PrioridadeRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.mudarPrioridade(UsuarioLogado.de(jwt), id, request.prioridade());
    }

    @GetMapping("/{id}/comentarios")
    public List<ComentarioResponse> comentarios(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.comentarios(UsuarioLogado.de(jwt), id);
    }

    @PostMapping("/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse comentar(@PathVariable Long id, @Valid @RequestBody ComentarioRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.comentar(UsuarioLogado.de(jwt), id, request.texto());
    }

    @GetMapping("/{id}/historico")
    public List<HistoricoResponse> historico(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return chamadoService.historico(UsuarioLogado.de(jwt), id);
    }
}
