package dev.henrique.chamados.chamado;

import java.util.ArrayList;
import java.util.List;

import dev.henrique.chamados.auth.UsuarioLogado;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

final class ChamadoEspecificacoes {
    private ChamadoEspecificacoes() {
    }

    static Specification<Chamado> busca(UsuarioLogado usuario, FiltroChamados filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();

            // solicitante só vê os próprios chamados, independente do filtro
            if (!usuario.ehAtendente()) {
                condicoes.add(cb.equal(root.get("solicitanteId"), usuario.id()));
            } else if (filtro.meus()) {
                condicoes.add(cb.equal(root.get("responsavelId"), usuario.id()));
            } else if (filtro.responsavelId() != null) {
                condicoes.add(cb.equal(root.get("responsavelId"), filtro.responsavelId()));
            }
            if (filtro.status() != null) {
                condicoes.add(cb.equal(root.get("status"), filtro.status()));
            }
            if (filtro.prioridade() != null) {
                condicoes.add(cb.equal(root.get("prioridade"), filtro.prioridade()));
            }
            if (filtro.busca() != null && !filtro.busca().isBlank()) {
                String padrao = "%" + escaparLike(filtro.busca().trim().toLowerCase()) + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(root.<String>get("titulo")), padrao, '\\'),
                        cb.like(cb.lower(root.<String>get("descricao")), padrao, '\\')));
            }

            // a mesma Specification é usada no COUNT da paginação, e lá não pode ter ORDER BY
            boolean ehContagem = query == null || Long.class == query.getResultType()
                    || long.class == query.getResultType();
            if (!ehContagem) {
                query.orderBy(ordem(root, cb, filtro.ordenacao()));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    private static List<Order> ordem(Root<Chamado> root, CriteriaBuilder cb, Ordenacao ordenacao) {
        return switch (ordenacao == null ? Ordenacao.PRIORIDADE : ordenacao) {
            case RECENTES -> List.of(cb.desc(root.get("criadoEm")), cb.desc(root.get("id")));
            case ANTIGOS -> List.of(cb.asc(root.get("criadoEm")), cb.asc(root.get("id")));
            case PRIORIDADE -> {
                // prioridade é varchar, em ordem alfabética ficaria ALTA, BAIXA, MEDIA
                var peso = cb.<Prioridade, Integer>selectCase(root.<Prioridade>get("prioridade"))
                        .when(Prioridade.ALTA, 0)
                        .when(Prioridade.MEDIA, 1)
                        .otherwise(2);
                yield List.of(cb.asc(peso), cb.asc(root.get("criadoEm")), cb.asc(root.get("id")));
            }
        };
    }

    static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
