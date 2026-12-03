package dev.henrique.chamados.support;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
public abstract class IntegracaoBase {
    protected static final String SENHA = "senha-forte-123";
    protected static final String CARLA = "carla@exemplo.com";
    protected static final String DIEGO = "diego@exemplo.com";
    protected static final String SENHA_ATENDENTE = "atendente123";

    @Autowired
    private WebApplicationContext contexto;

    protected MockMvc mvc;

    @BeforeEach
    void montarMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    protected String cadastrar(String nome) throws Exception {
        String email = "s-" + UUID.randomUUID() + "@teste.com";
        mvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"%s","email":"%s","senha":"%s"}""".formatted(nome, email, SENHA)))
                .andExpect(status().isCreated());
        return email;
    }

    protected String login(String email, String senha) throws Exception {
        String corpo = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","senha":"%s"}""".formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    protected String novoSolicitante(String nome) throws Exception {
        return login(cadastrar(nome), SENHA);
    }

    protected String atendente(String email) throws Exception {
        return login(email, SENHA_ATENDENTE);
    }

    protected long abrirChamado(String token, String titulo, String prioridade) throws Exception {
        String corpo = mvc.perform(post("/api/v1/chamados")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"%s","descricao":"Descrição com detalhes suficientes.","prioridade":"%s"}"""
                                .formatted(titulo, prioridade)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}
