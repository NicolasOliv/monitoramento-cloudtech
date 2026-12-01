package com.senai.monitoramento.models;

/**
 * Um registro operacional de uma maquina (RF02): consumo de energia, horario de
 * acionamento e quantidade de pecas produzidas.
 *
 * O campo `id` identifica o registro em si e e gerado pela aplicacao; o campo
 * `maquinaId` diz a qual maquina o registro pertence. Sao coisas diferentes:
 * sem o `id` proprio nao seria possivel alterar (PUT) nem excluir (DELETE) um
 * registro especifico, porque uma mesma maquina produz varios registros.
 */
public class RegistroProducao {

    private Long id;
    private Long maquinaId;
    private Double consumoKw;
    private String horarioAcionamento;
    private Integer pecasProduzidas;

    /** Construtor vazio: exigido pelo Jackson para desserializar o JSON. */
    public RegistroProducao() {
    }

    public RegistroProducao(Long id, Long maquinaId, Double consumoKw,
                            String horarioAcionamento, Integer pecasProduzidas) {
        this.id = id;
        this.maquinaId = maquinaId;
        this.consumoKw = consumoKw;
        this.horarioAcionamento = horarioAcionamento;
        this.pecasProduzidas = pecasProduzidas;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMaquinaId() {
        return maquinaId;
    }

    public void setMaquinaId(Long maquinaId) {
        this.maquinaId = maquinaId;
    }

    public Double getConsumoKw() {
        return consumoKw;
    }

    public void setConsumoKw(Double consumoKw) {
        this.consumoKw = consumoKw;
    }

    public String getHorarioAcionamento() {
        return horarioAcionamento;
    }

    public void setHorarioAcionamento(String horarioAcionamento) {
        this.horarioAcionamento = horarioAcionamento;
    }

    public Integer getPecasProduzidas() {
        return pecasProduzidas;
    }

    public void setPecasProduzidas(Integer pecasProduzidas) {
        this.pecasProduzidas = pecasProduzidas;
    }
}
