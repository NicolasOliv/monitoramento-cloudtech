package com.senai.monitoramento;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de fumaca (smoke test): sobe o contexto inteiro da aplicacao.
 *
 * Nao verifica nenhuma regra de negocio — verifica que a aplicacao INICIA. Se
 * houver anotacao duplicada, bean faltando ou erro de configuracao, este teste
 * falha antes de qualquer outro, e o pipeline barra o commit.
 */
@SpringBootTest
class MonitoramentoApplicationTests {

    @Test
    void contextLoads() {
    }
}
