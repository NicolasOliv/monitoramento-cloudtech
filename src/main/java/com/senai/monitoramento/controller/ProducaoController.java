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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.senai.monitoramento.models.RegistroProducao;

/**
 * Registro e consulta dos dados de producao e consumo (RF02 e RF04).
 *
 * Cada registro guarda o consumo em kW, o horario de acionamento e a
 * quantidade de pecas produzidas de uma maquina. O conjunto dos registros de
 * uma maquina e o seu historico de producao e consumo (item "f" do enunciado),
 * consultavel por GET /producao?maquinaId=1.
 */
@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final List<RegistroProducao> registros = new CopyOnWriteArrayList<>();
    private final AtomicLong proximoId = new AtomicLong(1);

    /** Carga inicial, para a API ja responder com historico nos prints. */
    public ProducaoController() {
        registrarInterno(new RegistroProducao(null, 1L, 12.5, "08:30", 150));
        registrarInterno(new RegistroProducao(null, 1L, 11.8, "13:45", 132));
        registrarInterno(new RegistroProducao(null, 2L, 23.4, "09:10", 410));
    }

    /**
     * GET /producao — lista os registros de producao (RF04).
     *
     * O parametro maquinaId e opcional: sem ele devolve tudo; com ele, so o
     * historico daquela maquina.
     */
    @GetMapping
    public List<RegistroProducao> listar(@RequestParam(required = false) Long maquinaId) {
        if (maquinaId == null) {
            return registros;
        }
        return registros.stream()
                .filter(r -> maquinaId.equals(r.getMaquinaId()))
                .toList();
    }

    /** GET /producao/{id} — um registro especifico. */
    @GetMapping("/{id}")
    public ResponseEntity<RegistroProducao> buscarPorId(@PathVariable Long id) {
        return buscar(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** POST /producao — registra dados operacionais de uma maquina (RF02). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroProducao registrar(@RequestBody RegistroProducao registro) {
        return registrarInterno(registro);
    }

    /** PUT /producao/{id} — corrige um registro ja lancado. */
    @PutMapping("/{id}")
    public ResponseEntity<RegistroProducao> alterar(@PathVariable Long id, @RequestBody RegistroProducao dados) {
        Optional<RegistroProducao> encontrado = buscar(id);
        if (encontrado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        RegistroProducao registro = encontrado.get();
        registro.setMaquinaId(dados.getMaquinaId());
        registro.setConsumoKw(dados.getConsumoKw());
        registro.setHorarioAcionamento(dados.getHorarioAcionamento());
        registro.setPecasProduzidas(dados.getPecasProduzidas());
        return ResponseEntity.ok(registro);
    }

    /** DELETE /producao/{id} — remove um registro lancado por engano. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        boolean removido = registros.removeIf(r -> r.getId().equals(id));
        return removido ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private RegistroProducao registrarInterno(RegistroProducao registro) {
        registro.setId(proximoId.getAndIncrement());
        registros.add(registro);
        return registro;
    }

    private Optional<RegistroProducao> buscar(Long id) {
        return registros.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }
}
