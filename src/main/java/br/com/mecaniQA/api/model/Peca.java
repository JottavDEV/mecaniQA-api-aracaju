package br.com.mecaniQA.api.model;

import br.com.mecaniQA.api.enums.CategoriaPeca;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "peca")
public class Peca {

    // ===================== ATRIBUTOS =====================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_sku", nullable = false)
    private long codigoSKU;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "codigo_barras", nullable = false)
    private long codigobarras;

    @Column(name = "fornecedor", nullable = false, length = 150)
    private String fornecedor;

    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    @Column(name = "preco_custo", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoCusto = BigDecimal.ZERO;

    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoVenda = BigDecimal.ZERO;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;
    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;
    @Column(name = "tamanho", nullable = true, length = 50)
    private String tamanho;
    @Column(name = "cor", nullable = true, length = 50)
    private String cor;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false)
    private CategoriaPeca categoriaPeca;

    // ===================== CONSTRUTOR =====================
    public Peca() {
    }

    // ===================== GETTERS =====================
    public long getCodigoSKU() {
        return codigoSKU;
    }

    public String getNome() {
        return nome;
    }

    public long getCodigobarras() {
        return codigobarras;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoCusto() {
        return precoCusto.doubleValue();
    }

    public double getPrecoVenda() {
        return precoVenda.doubleValue();
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public String getTamanho() {
        return tamanho;
    }

    public String getCor() {
        return cor;
    }

    public CategoriaPeca getCategoriaPeca() {
        return categoriaPeca;
    }

    // ===================== SETTERS =====================
    public void setCodigoSKU(long novoCodigo) {
        codigoSKU = novoCodigo;
    }

    public void setNome(String novoNome) {
        nome = novoNome;
    }

    public void setCodigobarras(long novoCodigobarras) {
        codigobarras = novoCodigobarras;
    }

    public void setFornecedor(String novoFornecedor) {
        fornecedor = novoFornecedor;
    }

    public void setQuantidade(int novoQuantidade) {
        quantidade = novoQuantidade;
    }

    public void setPrecoCusto(double novoPrecoCusto) {
        precoCusto = BigDecimal.valueOf(novoPrecoCusto).setScale(2, RoundingMode.HALF_UP);
    }

    public void setPrecoVenda(double novoPrecoVenda) {
        precoVenda = BigDecimal.valueOf(novoPrecoVenda).setScale(2, RoundingMode.HALF_UP);
    }

    public void setDataCadastro(LocalDateTime novaDataCadastro) {
        dataCadastro = novaDataCadastro;
    }

    public void setDataAtualizacao(LocalDateTime novaDataAtualizacao) {
        dataAtualizacao = novaDataAtualizacao;
    }

    public void setTamanho(String novoTamanho) {
        tamanho = novoTamanho;
    }

    public void setCor(String novaCor) {
        cor = novaCor;
    }

    public void setCategoriaPeca(CategoriaPeca novaCategoriaPeca) {
        categoriaPeca = novaCategoriaPeca;
    }

    @PrePersist
    private void antesDeInserir() {
        LocalDateTime agora = LocalDateTime.now();
        if (dataCadastro == null) dataCadastro = agora;
        if (dataAtualizacao == null) dataAtualizacao = agora;
    }

    @PreUpdate
    private void antesDeAtualizar() {
        dataAtualizacao = LocalDateTime.now();
    }
}
