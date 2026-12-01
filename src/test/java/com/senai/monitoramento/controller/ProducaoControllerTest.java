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
 * Testes do registro e da consulta de producao (RF02 e RF04).
 *
 * Os testes nao dependem da ordem de execucao: cada teste que altera ou exclui
 * um registro cria o seu proprio antes, em vez de mexer nos tres registros da
 * carga inicial.
 */
@WebMvcTest(ProducaoController.class)
class ProducaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Teste — a consulta devolve os registros de producao e consumo (RF04). */
    @Test
    @DisplayName("GET /producao deve responder 200 com os registros de producao")
    void listarProducao() throws Exception {
        mockMvc.perform(get("/producao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].maquinaId").value(1))
                .andExpect(jsonPath("$[0].consumoKw").value(12.5))
                .andExpect(jsonPath("$[0].horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$[0].pecasProduzidas").value(150));
    }

    /** Teste — o historico de uma maquina especifica (item "f" do enunciado). */
    @Test
    @DisplayName("GET /producao?maquinaId=2 deve devolver so os registros daquela maquina")
    void listarProducaoPorMaquina() throws Exception {
        mockMvc.perform(get("/producao").param("maquinaId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].maquinaId").value(2))
                .andExpect(jsonPath("$[0].pecasProduzidas").value(410));
    }

    /** Teste e) — o registro armazena consumo, horario e pecas produzidas (RF02). */
    @Test
    @DisplayName("POST /producao deve responder 201 e devolver o registro com id")
    void registrarProducao() throws Exception {
        String registro = """
                {
                  "maquinaId": 1,
                  "consumoKw": 12.5,
                  "horarioAcionamento": "08:30",
                  "pecasProduzidas": 150
                }
                """;

        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.maquinaId").value(1))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150));
    }

    /** Teste — consultar um registro que nao existe responde 404. */
    @Test
    @DisplayName("GET /producao/{id} inexistente deve responder 404")
    void consultarRegistroInexistente() throws Exception {
        mockMvc.perform(get("/producao/9999"))
                .andExpect(status().isNotFound());
    }

    /** Teste — a correcao de um registro responde 200 com os dados atualizados. */
    @Test
    @DisplayName("PUT /producao/{id} deve responder 200 com os dados atualizados")
    void alterarRegistro() throws Exception {
        String novo = """
                {
                  "maquinaId": 3,
                  "consumoKw": 8.2,
                  "horarioAcionamento": "07:00",
                  "pecasProduzidas": 90
                }
                """;

        String resposta = mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(novo))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        String corrigido = """
                {
                  "maquinaId": 3,
                  "consumoKw": 9.6,
                  "horarioAcionamento": "07:15",
                  "pecasProduzidas": 105
                }
                """;

        mockMvc.perform(put("/producao/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corrigido))
                .andExpect(status().isOk())
                // (int) e necessario: o JsonPath devolve Integer para numeros
                // pequenos, e comparar Integer com Long falharia.
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.consumoKw").value(9.6))
                .andExpect(jsonPath("$.pecasProduzidas").value(105));
    }

    /** Teste — a exclusao responde 204 e o registro deixa de existir. */
    @Test
    @DisplayName("DELETE /producao/{id} deve responder 204 e remover o registro")
    void removerRegistro() throws Exception {
        String descartavel = """
                {
                  "maquinaId": 1,
                  "consumoKw": 1.0,
                  "horarioAcionamento": "23:59",
                  "pecasProduzidas": 1
                }
                """;

        String resposta = mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(descartavel))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = extrairId(resposta);

        mockMvc.perform(delete("/producao/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/producao/" + id))
                .andExpect(status().isNotFound());
    }

    /**
     * Le o campo "id" do JSON devolvido pelo registro.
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
