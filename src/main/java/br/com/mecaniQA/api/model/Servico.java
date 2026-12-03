package br.com.mecaniQA.api.model;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "servico")
public class Servico {

    // ===================== ATRIBUTOS =====================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_servico", nullable = false)
    private long codigoServico;

    @Column(name = "nome_servico", nullable = false, length = 150)
    private String nomeServico;

    @Column(name = "descricao_servico", nullable = false, length = 500)
    private String descricaoServico;

    @Column(name = "tempo_estimado_minutos", nullable = false)
    private int tempoEstimadoMinutos;

    @Column(name = "custo_tabelado", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoTabelado = BigDecimal.ZERO;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    // ===================== CONSTRUTOR =====================
    public Servico() {
    }

    // ===================== GETTERS =====================
    public long getCodigoServico() {
        return codigoServico;
    }

    public String getNomeServico() {
        return nomeServico;
    }

    public String getDescricaoServico() {
        return descricaoServico;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public double getCustoTabelado() {
        return custoTabelado.doubleValue();
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    // ===================== SETTERS =====================
    public void setCodigoServico(long novoCodigoServico) {
        codigoServico = novoCodigoServico;
    }

    public void setNomeServico(String novoNomeServico) {
        nomeServico = novoNomeServico;
    }

    public void setDescricaoServico(String novoDescricao) {
        descricaoServico = novoDescricao;
    }

    public void setTempoEstimadoMinutos(int novoTempoEstimadoMinutos) {
        tempoEstimadoMinutos = novoTempoEstimadoMinutos;
    }

    public void setCustoTabelado(double custoTabelado) {
        this.custoTabelado = BigDecimal.valueOf(custoTabelado).setScale(2, RoundingMode.HALF_UP);
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    @PrePersist
    private void antesDeInserir() {
        LocalDateTime agora = LocalDateTime.now();
        if (dataCriacao == null) dataCriacao = agora;
        if (dataAtualizacao == null) dataAtualizacao = agora;
    }

    @PreUpdate
    private void antesDeAtualizar() {
        dataAtualizacao = LocalDateTime.now();
    }
}
