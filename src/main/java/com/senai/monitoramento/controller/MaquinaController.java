package com.senai.monitoramento.controller;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.senai.monitoramento.models.Maquina;

/**
 * Cadastro e consulta das maquinas monitoradas (RF01 e RF03).
 *
 * Os dados ficam em memoria, em uma lista dentro do proprio controller. Isso
 * atende ao enunciado, que nao pede banco de dados, mas tem uma consequencia
 * que precisa ser dita: reiniciar a aplicacao devolve a lista ao estado
 * inicial. Na nuvem, um novo deploy tem o mesmo efeito.
 *
 * A lista e uma CopyOnWriteArrayList e o contador um AtomicLong porque um
 * servidor web atende varias requisicoes ao mesmo tempo, em threads
 * diferentes. Com ArrayList e um long comum, dois cadastros simultaneos
 * poderiam receber o mesmo id ou corromper a lista.
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final List<Maquina> maquinas = new CopyOnWriteArrayList<>();
    private final AtomicLong proximoId = new AtomicLong(1);

    /**
     * Carga inicial: a API ja responde com conteudo na primeira chamada, o que
     * evita um GET /maquinas devolvendo lista vazia nos prints de evidencia.
     */
    public MaquinaController() {
        cadastrarInterno(new Maquina(null, "Maquina CNC 01", "CNC", "Usinagem", "em operacao"));
        cadastrarInterno(new Maquina(null, "Prensa Hidraulica 02", "Prensa", "Estamparia", "em operacao"));
        cadastrarInterno(new Maquina(null, "Injetora 03", "Injetora", "Plasticos", "em manutencao"));
    }

    /** GET /maquinas — lista todas as maquinas cadastradas (RF03). */
    @GetMapping
    public List<Maquina> listar() {
        return maquinas;
    }

    /**
     * GET /maquinas/{id} — uma maquina especifica.
     *
     * Devolve 404 quando o id nao existe, em vez de 200 com corpo vazio: quem
     * consome a API precisa conseguir distinguir "nao encontrei" de "encontrei
     * e esta vazio".
     */
    @GetMapping("/{id}")
    public ResponseEntity<Maquina> buscarPorId(@PathVariable Long id) {
        return buscar(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /maquinas/cadastro — cadastra uma maquina (RF01).
     *
     * Responde 201 Created, e nao 200 OK: o recurso passou a existir por causa
     * desta requisicao, e e o codigo que o enunciado pede.
     */
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public Maquina cadastrar(@RequestBody Maquina maquina) {
        return cadastrarInterno(maquina);
    }

    /** PUT /maquinas/{id} — atualiza os dados de uma maquina existente. */
    @PutMapping("/{id}")
    public ResponseEntity<Maquina> alterar(@PathVariable Long id, @RequestBody Maquina dados) {
        Optional<Maquina> encontrada = buscar(id);
        if (encontrada.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Maquina maquina = encontrada.get();
        maquina.setNome(dados.getNome());
        maquina.setTipo(dados.getTipo());
        maquina.setSetor(dados.getSetor());
        maquina.setStatus(dados.getStatus());
        return ResponseEntity.ok(maquina);
    }

    /**
     * DELETE /maquinas/{id} — remove uma maquina.
     *
     * 204 No Content quando remove: a operacao deu certo e nao ha corpo a
     * devolver. 404 quando o id nao existe.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        boolean removida = maquinas.removeIf(m -> m.getId().equals(id));
        return removida ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /** Usado pelo POST e pela carga inicial: o id e sempre gerado pela API. */
    private Maquina cadastrarInterno(Maquina maquina) {
        maquina.setId(proximoId.getAndIncrement());
        maquinas.add(maquina);
        return maquina;
    }

    private Optional<Maquina> buscar(Long id) {
        return maquinas.stream()
                .filter(m -> m.getId().equals(id))
                .findFirst();
    }
}
