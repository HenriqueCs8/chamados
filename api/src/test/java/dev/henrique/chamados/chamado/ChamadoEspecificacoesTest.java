package dev.henrique.chamados.chamado;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChamadoEspecificacoesTest {
    @Test
    void buscaTrataPorcentagemESublinhadoComoTexto() {
        assertThat(ChamadoEspecificacoes.escaparLike("100%_ok\\")).isEqualTo("100\\%\\_ok\\\\");
        assertThat(ChamadoEspecificacoes.escaparLike("impressora")).isEqualTo("impressora");
    }
}
