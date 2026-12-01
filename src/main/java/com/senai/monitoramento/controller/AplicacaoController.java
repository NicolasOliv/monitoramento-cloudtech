package com.senai.monitoramento.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de apresentacao e diagnostico da aplicacao.
 *
 * Nao tem estado nem regra de negocio: existe para responder "a API esta no
 * ar?" (RF05) e "qual versao esta publicada?". Sao as duas rotas que se olha
 * primeiro depois de um deploy, antes de testar qualquer funcionalidade.
 */
@RestController
public class AplicacaoController {

    /** Versao da aplicacao, exibida em GET /versao. */
    private static final String VERSAO = "1.0.0";

    /** GET / — pagina inicial da API. */
    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "aplicacao", "API de Monitoramento de Maquinas Industriais",
                "empresa", "CloudTech Solutions",
                "versao", VERSAO,
                "endpoints", List.of("/", "/status", "/versao", "/maquinas", "/maquinas/cadastro", "/producao"));
    }

    /**
     * GET /status — diagnostico de disponibilidade (RF05).
     *
     * E esta rota que a plataforma de nuvem consulta para saber se a aplicacao
     * subiu, e tambem a primeira evidencia a registrar depois do deploy.
     */
    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of(
                "status", "online",
                "mensagem", "Aplicacao de monitoramento em execucao");
    }

    /** GET /versao — versao da aplicacao publicada. */
    @GetMapping("/versao")
    public Map<String, String> versao() {
        return Map.of(
                "versao", VERSAO,
                "aplicacao", "monitoramento-maquinas");
    }
}
