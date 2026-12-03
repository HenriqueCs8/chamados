package dev.henrique.chamados.chamado;

public record FiltroChamados(String busca, StatusChamado status, Prioridade prioridade, Long responsavelId,
        boolean meus, Ordenacao ordenacao) {
}
