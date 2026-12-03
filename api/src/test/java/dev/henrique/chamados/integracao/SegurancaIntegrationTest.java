package dev.henrique.chamados.integracao;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.henrique.chamados.support.IntegracaoBase;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class SegurancaIntegrationTest extends IntegracaoBase {
    @Test
    void semToken_responde401EmProblemDetail() throws Exception {
        mvc.perform(get("/api/v1/chamados"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/erros/nao-autenticado"));
    }

    @Test
    void RC05_solicitanteNaoAssumeNemMudaPrioridade_403() throws Exception {
        String ana = novoSolicitante("Ana");
        long id = abrirChamado(ana, "Mouse quebrado", "BAIXA");

        mvc.perform(post("/api/v1/chamados/{id}/assumir", id).header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/erros/acesso-negado"));
        mvc.perform(patch("/api/v1/chamados/{id}/prioridade", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(ana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prioridade\":\"ALTA\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios/atendentes").header(HttpHeaders.AUTHORIZATION, bearer(ana)))
                .andExpect(status().isForbidden());
    }

    @Test
    void RC04_solicitanteNaoVeChamadoDeOutro_404() throws Exception {
        String ana = novoSolicitante("Ana");
        String bruno = novoSolicitante("Bruno");
        long daAna = abrirChamado(ana, "Notebook lento", "MEDIA");

        mvc.perform(get("/api/v1/chamados/{id}", daAna).header(HttpHeaders.AUTHORIZATION, bearer(bruno)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/chamados/{id}/comentarios", daAna)
                        .header(HttpHeaders.AUTHORIZATION, bearer(bruno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"posso ver?\"}"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/chamados").param("busca", "Notebook lento")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bruno)))
                .andExpect(jsonPath("$.totalElementos").value(0));
    }

    @Test
    void RC01_cadastroIgnoraPerfilEnviadoECriaSolicitante() throws Exception {
        mvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Esperto","email":"esperto-%d@teste.com","senha":"senha-forte-123","perfil":"ATENDENTE"}"""
                                .formatted(System.nanoTime())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("SOLICITANTE"));
    }

    @Test
    void atendenteVeChamadoDeQualquerUm_eListaDeAtendentes() throws Exception {
        long id = abrirChamado(novoSolicitante("Gil"), "Cadeira quebrada", "BAIXA");
        String carla = atendente(CARLA);

        mvc.perform(get("/api/v1/chamados/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(carla)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/usuarios/atendentes").header(HttpHeaders.AUTHORIZATION, bearer(carla)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem("Carla Lima (TI)")));
    }

    @Test
    void loginErrado_mesmaRespostaParaEmailInexistenteESenhaErrada() throws Exception {
        for (String email : new String[] {CARLA, "ninguem@teste.com"}) {
            mvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"email":"%s","senha":"senha-errada-1"}""".formatted(email)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos"));
        }
    }
}
