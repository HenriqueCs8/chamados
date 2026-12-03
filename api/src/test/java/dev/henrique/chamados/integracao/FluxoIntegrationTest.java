package dev.henrique.chamados.integracao;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.henrique.chamados.support.IntegracaoBase;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class FluxoIntegrationTest extends IntegracaoBase {
    @Test
    void abrirAssumirComentarResolverEReabrir() throws Exception {
        String ana = novoSolicitante("Ana");
        String carla = atendente(CARLA);
        long id = abrirChamado(ana, "Impressora do 3º andar", "MEDIA");

        mvc.perform(get("/api/v1/chamados/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.solicitante.nome").value("Ana"))
                .andExpect(jsonPath("$.acoesPermitidas", contains("COMENTAR")));

        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(carla)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_ATENDIMENTO"))
                .andExpect(jsonPath("$.responsavel.nome").value("Carla Lima (TI)"));

        mvc.perform(post("/api/v1/chamados/{id}/comentarios", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"Continua sem imprimir.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor.nome").value("Ana"));

        mvc.perform(post("/api/v1/chamados/{id}/resolver", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(carla))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"solucao\":\"Troquei o toner e limpei a fila.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVIDO"))
                .andExpect(jsonPath("$.resolvidoEm").isNotEmpty());

        mvc.perform(post("/api/v1/chamados/{id}/comentarios", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"Obrigada!\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("/erros/chamado-resolvido"));

        mvc.perform(post("/api/v1/chamados/{id}/reabrir", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Voltou a travar hoje cedo.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.responsavel").doesNotExist());

        mvc.perform(get("/api/v1/chamados/{id}/comentarios", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[1].texto", startsWith("Solução: ")))
                .andExpect(jsonPath("$[2].texto", startsWith("Reaberto: ")));

        mvc.perform(get("/api/v1/chamados/{id}/historico", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].campo").value("STATUS"))
                .andExpect(jsonPath("$[0].valorNovo").value("EM_ATENDIMENTO"))
                .andExpect(jsonPath("$[2].valorNovo").value("RESOLVIDO"))
                .andExpect(jsonPath("$[2].autor.nome").value("Carla Lima (TI)"));
    }

    @Test
    void RC07_outroAtendenteNaoResolveChamadoQueNaoEDele() throws Exception {
        String solicitante = novoSolicitante("Bia");
        long id = abrirChamado(solicitante, "Sem acesso à VPN", "ALTA");
        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(atendente(CARLA))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/chamados/{id}/resolver", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(atendente(DIEGO)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"solucao\":\"Reiniciei o roteador.\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("/erros/nao-responsavel"));
    }

    @Test
    void RC11_assumirChamadoJaAssumido_responde409() throws Exception {
        String solicitante = novoSolicitante("Caio");
        long id = abrirChamado(solicitante, "Monitor piscando", "BAIXA");
        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(atendente(CARLA))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(atendente(DIEGO))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/erros/ja-assumido"));
    }

    @Test
    void RC03_RC08_validacoes_respondem400ComOsCampos() throws Exception {
        String token = novoSolicitante("Davi");

        mvc.perform(post("/api/v1/chamados")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"oi\",\"descricao\":\"curta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/erros/validacao"))
                .andExpect(jsonPath("$.erros", hasSize(3)));

        long id = abrirChamado(token, "Teclado com teclas falhando", "BAIXA");
        String carla = atendente(CARLA);
        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(carla)));
        mvc.perform(post("/api/v1/chamados/{id}/resolver", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(carla))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"solucao\":\"ok\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("solucao"));
    }

    @Test
    void lista_filtraPorStatusPrioridadeEBusca_eOrdenaPorPrioridade() throws Exception {
        String token = novoSolicitante("Eva");
        String marca = "zx" + System.nanoTime();
        abrirChamado(token, "Baixa " + marca, "BAIXA");
        abrirChamado(token, "Alta " + marca, "ALTA");
        long media = abrirChamado(token, "Media " + marca, "MEDIA");
        mvc.perform(patch("/api/v1/chamados/{id}/prioridade", media)
                        .header(HttpHeaders.AUTHORIZATION, bearer(atendente(CARLA)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prioridade\":\"MEDIA\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/chamados").param("busca", marca).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.conteudo[*].prioridade", contains("ALTA", "MEDIA", "BAIXA")));

        mvc.perform(get("/api/v1/chamados").param("busca", marca).param("prioridade", "ALTA")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.conteudo[0].titulo").value("Alta " + marca));

        mvc.perform(get("/api/v1/chamados").param("busca", marca).param("status", "RESOLVIDO")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$.totalElementos").value(0));

        mvc.perform(get("/api/v1/chamados").param("busca", marca).param("size", "2").param("page", "1")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(jsonPath("$.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.totalPaginas").value(2));
    }

    @Test
    void filtroComValorInvalido_responde400() throws Exception {
        mvc.perform(get("/api/v1/chamados").param("status", "QUALQUER")
                        .header(HttpHeaders.AUTHORIZATION, bearer(novoSolicitante("Fabi"))))
                .andExpect(status().isBadRequest());
    }
}
