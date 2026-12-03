package dev.henrique.chamados.shared.web;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

public record Pagina<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {
    public static <E, T> Pagina<T> de(Page<E> page, Function<E, T> converter) {
        return new Pagina<>(page.getContent().stream().map(converter).toList(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
