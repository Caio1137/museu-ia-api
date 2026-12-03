package br.com.museuia.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Teste de INTEGRAÇÃO: sobe a aplicação inteira com um H2 em memória e chama os endpoints
 * como o app faria, conferindo status HTTP, validação e gravação no banco.
 */
@SpringBootTest
@ActiveProfiles("test")
class ApiIntegracaoTest {

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void prepararMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    @DisplayName("Fluxo completo: abre sessão, registra eventos, consulta progresso e resumo")
    void fluxoCompletoDeUmaSessao() throws Exception {
        String id = "3d6f0a1e-1111-4222-8333-444455556666";
        String sessao = "{\"id\":\"" + id + "\",\"plataforma\":\"web\",\"versaoApp\":\"1.0.0\"}";

        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(sessao))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/sessoes/" + id));

        // Reenviar a mesma sessão não duplica: devolve 200 com a existente
        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(sessao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id));

        mvc.perform(post("/api/interacoes").contentType(MediaType.APPLICATION_JSON)
                .content(evento(id, "ERA_ACESSADA", "2", null)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.eixo").value("IA"))
            .andExpect(jsonPath("$.recebidoEm").exists());

        String lote = "{\"interacoes\":[" + evento(id, "RESPOSTA_ENVIADA", "2", "true") + ","
            + evento(id, "RESPOSTA_ENVIADA", "2", "false") + "]}";
        mvc.perform(post("/api/interacoes/lote").contentType(MediaType.APPLICATION_JSON).content(lote))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(get("/api/sessoes/{id}/progresso", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.periodos[1].acessado").value(true))
            .andExpect(jsonPath("$.periodos[1].respostas").value(2))
            .andExpect(jsonPath("$.periodos[1].acertos").value(1));

        mvc.perform(get("/api/interacoes").param("sessaoId", id).param("tipo", "RESPOSTA_ENVIADA"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(get("/api/analytics/resumo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.eventosPorTipo.RESPOSTA_ENVIADA").isNumber())
            .andExpect(jsonPath("$.periodos.length()").value(5));
    }

    @Test
    @DisplayName("400 com o campo inválido quando o período está fora de 1 a 5")
    void recusaPeriodoForaDoIntervalo() throws Exception {
        String id = abrirSessao("aaaaaaaa-1111-4222-8333-000000000001");
        mvc.perform(post("/api/interacoes").contentType(MediaType.APPLICATION_JSON)
                .content(evento(id, "ERA_ACESSADA", "9", null)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos[0].campo").value("periodo"));
    }

    @Test
    @DisplayName("400 quando uma resposta não diz se está correta")
    void recusaRespostaSemResultado() throws Exception {
        String id = abrirSessao("aaaaaaaa-1111-4222-8333-000000000002");
        mvc.perform(post("/api/interacoes").contentType(MediaType.APPLICATION_JSON)
                .content(evento(id, "RESPOSTA_ENVIADA", "1", null)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos[0].campo").value("resultadoInformadoQuandoNecessario"));
    }

    @Test
    @DisplayName("400 quando o tipo de evento não existe")
    void recusaTipoDeEventoDesconhecido() throws Exception {
        String id = abrirSessao("aaaaaaaa-1111-4222-8333-000000000003");
        mvc.perform(post("/api/interacoes").contentType(MediaType.APPLICATION_JSON)
                .content(evento(id, "PULOU_NA_PISCINA", "1", null)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("404 quando a sessão não existe")
    void recusaSessaoInexistente() throws Exception {
        mvc.perform(post("/api/interacoes").contentType(MediaType.APPLICATION_JSON)
                .content(evento("bbbbbbbb-1111-4222-8333-000000000000", "ERA_ACESSADA", "1", null)))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/sessoes/{id}/progresso", "bbbbbbbb-1111-4222-8333-000000000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("400 quando o filtro de consulta é inválido")
    void recusaFiltroInvalido() throws Exception {
        mvc.perform(get("/api/interacoes").param("periodo", "9"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos[0].campo").value("periodo"));
        mvc.perform(get("/api/interacoes").param("sessaoId", "nao-e-uuid"))
            .andExpect(status().isBadRequest());
    }

    private String abrirSessao(String id) throws Exception {
        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content("{\"id\":\"" + id + "\"}"))
            .andExpect(status().isCreated());
        return id;
    }

    private static String evento(String sessaoId, String tipo, String periodo, String correta) {
        return "{"
            + "\"sessaoId\":\"" + sessaoId + "\","
            + "\"tipoEvento\":\"" + tipo + "\","
            + "\"tela\":\"ERA_" + periodo + "\","
            + "\"periodo\":" + periodo + ","
            + "\"desafioId\":\"era" + periodo + "-quiz\","
            + "\"correta\":" + correta + ","
            + "\"pontuacao\":" + ("true".equals(correta) ? 100 : 0) + ","
            + "\"ocorridoEm\":\"2026-12-03T14:22:05.123Z\""
            + "}";
    }
}
