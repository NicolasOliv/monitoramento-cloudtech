package com.senai.monitoramento.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes do cadastro e da consulta de maquinas (RF01 e RF03).
 *
 * Os testes nao dependem da ordem de execucao, e isso e proposital: o
 * controller guarda as maquinas em memoria e o JUnit nao garante a ordem dos
 * metodos. Cada teste que precisa alterar ou excluir uma maquina cadastra a
 * sua propria antes, em vez de mexer nas tres maquinas da carga inicial.
 */
@WebMvcTest(MaquinaController.class)
class MaquinaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Teste d) — a listagem responde 200 com as maquinas cadastradas (RF03). */
    @Test
    @DisplayName("GET /maquinas deve responder 200 com a lista de maquinas")
    void listarMaquinas() throws Exception {
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Maquina CNC 01"))
                .andExpect(jsonPath("$[0].tipo").value("CNC"))
                .andExpect(jsonPath("$[0].setor").value("Usinagem"));
    }

    /** Teste c) — o cadastro aceita nome, tipo, setor e status e responde 201 (RF01). */
    @Test
    @DisplayName("POST /maquinas/cadastro deve responder 201 e devolver a maquina com id")
    void cadastrarMaquina() throws Exception {
        String maquina = """
                {
                  "nome": "Torno CNC 04",
                  "tipo": "Torno",
                  "setor": "Usinagem",
                  "status": "em operacao"
                }
                """;

        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maquina))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Torno CNC 04"))
                .andExpect(jsonPath("$.tipo").value("Torno"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operacao"));
    }

    /** Teste — a consulta por id devolve os dados daquela maquina. */
    @Test
    @DisplayName("GET /maquinas/{id} deve responder 200 com os dados da maquina")
    void consultarMaquinaPorId() throws Exception {
        mockMvc.perform(get("/maquinas/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Prensa Hidraulica 02"));
    }

    /** Teste f) — id inexistente responde 404, e nao 200 com corpo vazio. */
    @Test
    @DisplayName("GET /maquinas/{id} inexistente deve responder 404")
    void consultarMaquinaInexistente() throws Exception {
        mockMvc.perform(get("/maquinas/9999"))
                .andExpect(status().isNotFound());
    }

    /** Teste — a alteracao atualiza o status de funcionamento da maquina. */
    @Test
    @DisplayName("PUT /maquinas/{id} deve responder 200 com os dados atualizados")
    void alterarMaquina() throws Exception {
        String nova = """
                {
                  "nome": "Fresadora 05",
                  "tipo": "Fresadora",
                  "setor": "Usinagem",
                  "status": "em operacao"
                }
                """;

        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nova))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        String alterada = """
                {
                  "nome": "Fresadora 05",
                  "tipo": "Fresadora",
                  "setor": "Ferramentaria",
                  "status": "em manutencao"
                }
                """;

        mockMvc.perform(put("/maquinas/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alterada))
                .andExpect(status().isOk())
                // (int) e necessario: o JsonPath devolve Integer para numeros
                // pequenos, e comparar Integer com Long falharia.
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.setor").value("Ferramentaria"))
                .andExpect(jsonPath("$.status").value("em manutencao"));
    }

    /** Teste — a exclusao responde 204 e a maquina deixa de existir. */
    @Test
    @DisplayName("DELETE /maquinas/{id} deve responder 204 e remover a maquina")
    void removerMaquina() throws Exception {
        String descartavel = """
                {
                  "nome": "Maquina de Teste",
                  "tipo": "Teste",
                  "setor": "Teste",
                  "status": "parada"
                }
                """;

        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(descartavel))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        mockMvc.perform(delete("/maquinas/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isNotFound());
    }

    /** Teste — excluir um id que nao existe responde 404. */
    @Test
    @DisplayName("DELETE /maquinas/{id} inexistente deve responder 404")
    void removerMaquinaInexistente() throws Exception {
        mockMvc.perform(delete("/maquinas/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Le o campo "id" do JSON devolvido pelo cadastro.
     *
     * Feito com manipulacao de texto para o teste nao depender de nenhuma
     * biblioteca alem do que o starter de teste ja traz.
     */
    private long extrairId(String json) {
        int inicio = json.indexOf("\"id\"");
        int doisPontos = json.indexOf(':', inicio);
        int fim = doisPontos + 1;
        while (fim < json.length() && !Character.isDigit(json.charAt(fim))) {
            fim++;
        }
        int comeco = fim;
        while (fim < json.length() && Character.isDigit(json.charAt(fim))) {
            fim++;
        }
        return Long.parseLong(json.substring(comeco, fim));
    }
}
