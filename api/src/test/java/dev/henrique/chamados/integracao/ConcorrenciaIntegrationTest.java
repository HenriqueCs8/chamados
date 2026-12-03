package dev.henrique.chamados.integracao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import dev.henrique.chamados.auth.UsuarioLogado;
import dev.henrique.chamados.chamado.ChamadoService;
import dev.henrique.chamados.chamado.Prioridade;
import dev.henrique.chamados.chamado.dto.NovoChamadoRequest;
import dev.henrique.chamados.historico.HistoricoRepository;
import dev.henrique.chamados.shared.exception.ChamadoJaAssumidoException;
import dev.henrique.chamados.support.IntegracaoBase;
import dev.henrique.chamados.usuario.Perfil;
import dev.henrique.chamados.usuario.Usuario;
import dev.henrique.chamados.usuario.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;

class ConcorrenciaIntegrationTest extends IntegracaoBase {
    private enum Resultado { ASSUMIU, CONFLITO }

    @Autowired
    private ChamadoService chamadoService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private HistoricoRepository historicoRepository;

    @Test
    void RC11_dezAtendentesAssumemJuntos_soUmConsegue() throws Exception {
        Usuario solicitante = usuarioRepository.save(
                new Usuario("Solicitante", "c-" + System.nanoTime() + "@teste.com", "x", Perfil.SOLICITANTE));
        Long id = chamadoService.abrir(new UsuarioLogado(solicitante.getId(), Perfil.SOLICITANTE),
                new NovoChamadoRequest("Servidor de arquivos fora", "Ninguém acessa a pasta de rede", Prioridade.ALTA))
                .id();

        List<UsuarioLogado> atendentes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Usuario atendente = usuarioRepository.save(
                    new Usuario("Atendente " + i, "a" + i + "-" + System.nanoTime() + "@teste.com", "x",
                            Perfil.ATENDENTE));
            atendentes.add(new UsuarioLogado(atendente.getId(), Perfil.ATENDENTE));
        }

        ExecutorService threads = Executors.newFixedThreadPool(10);
        CountDownLatch largada = new CountDownLatch(1);
        List<Resultado> resultados = new ArrayList<>();
        try {
            List<Future<Resultado>> futuros = new ArrayList<>();
            for (UsuarioLogado atendente : atendentes) {
                Callable<Resultado> tentativa = () -> {
                    largada.await();
                    try {
                        chamadoService.assumir(atendente, id);
                        return Resultado.ASSUMIU;
                    } catch (ChamadoJaAssumidoException | OptimisticLockingFailureException e) {
                        return Resultado.CONFLITO;
                    }
                };
                futuros.add(threads.submit(tentativa));
            }
            largada.countDown();
            for (Future<Resultado> futuro : futuros) {
                resultados.add(futuro.get(30, TimeUnit.SECONDS));
            }
        } finally {
            threads.shutdownNow();
        }

        assertThat(resultados).filteredOn(r -> r == Resultado.ASSUMIU).hasSize(1);
        assertThat(resultados).filteredOn(r -> r == Resultado.CONFLITO).hasSize(9);
        assertThat(historicoRepository.countByChamadoId(id)).isEqualTo(2);
    }
}
