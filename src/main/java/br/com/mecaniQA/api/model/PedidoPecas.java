package br.com.mecaniQA.api.model;

import br.com.mecaniQA.api.enums.StatusPedido;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_pecas")
public class PedidoPecas {

    // ===================== ATRIBUTOS =====================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_pedido", nullable = false)
    private long codigoPedido;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemPedido> itens;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusPedido status;
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

    // ===================== CONSTRUTOR =====================
    public PedidoPecas() {
        this.itens = new ArrayList<>();
        this.status = StatusPedido.ORCANDO;
    }

    // ===================== GETTERS =====================
    public long getCodigoPedido() {
        return codigoPedido;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    // ===================== SETTERS =====================
    public void setCodigoPedido(long codigoPedido) {
        this.codigoPedido = codigoPedido;
    }

    public void setItens(List<ItemPedido> itens) {
        List<ItemPedido> novosItens = new ArrayList<>(itens);
        this.itens.clear();
        novosItens.forEach(this::adicionarItem);
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    // ===================== REGRAS =====================
    public void adicionarItem(ItemPedido item) {
        item.setPedido(this);
        this.itens.add(item);
    }

    public double getValorTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.getSubtotal();
        }
        return total;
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
