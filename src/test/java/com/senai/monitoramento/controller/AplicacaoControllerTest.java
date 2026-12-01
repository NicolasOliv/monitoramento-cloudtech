package com.senai.monitoramento.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes dos endpoints de apresentacao e diagnostico (JUnit 5 + MockMvc).
 *
 * @WebMvcTest(AplicacaoController.class) sobe apenas a camada web e apenas
 * este controller — nao sobe um servidor Tomcat de verdade nem o resto da
 * aplicacao. Por isso os testes rodam em segundos, o que os torna viaveis de
 * executar a cada push no pipeline de Integracao Continua.
 */
@WebMvcTest(AplicacaoController.class)
class AplicacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Teste a) — a pagina inicial responde corretamente. */
    @Test
    @DisplayName("GET / deve responder 200 identificando a aplicacao")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacao").value("API de Monitoramento de Maquinas Industriais"))
                .andExpect(jsonPath("$.endpoints").isArray());
    }

    /** Teste b) — o endpoint /status informa que a aplicacao esta online (RF05). */
    @Test
    @DisplayName("GET /status deve responder 200 com status online")
    void statusDaAplicacao() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicacao de monitoramento em execucao"));
    }

    /** Teste extra — /versao devolve a versao publicada. */
    @Test
    @DisplayName("GET /versao deve responder 200 com a versao da aplicacao")
    void versaoDaAplicacao() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }
}
