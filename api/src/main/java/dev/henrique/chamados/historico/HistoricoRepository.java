package dev.henrique.chamados.historico;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoricoRepository extends JpaRepository<Historico, Long> {
    List<Historico> findByChamadoIdOrderByCriadoEmAscIdAsc(Long chamadoId);

    long countByChamadoId(Long chamadoId);
}
