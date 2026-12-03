package br.com.mecaniQA.api.model;

import jakarta.persistence.*;

// ===================== ENTIDADE ASSOCIATIVA =====================
// Liga um Pedido de Peças a uma Peça, carregando o dado extra da
// relação (a quantidade), que não pertence nem à Peça nem ao Pedido.
@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_pedido", nullable = false)
    private PedidoPecas pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_sku", nullable = false)
    private Peca peca;

    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    public Long getId() { return id; }
    public PedidoPecas getPedido() { return pedido; }
    public void setPedido(PedidoPecas pedido) { this.pedido = pedido; }

    // ===================== CONSTRUTORES =====================
    public ItemPedido() {
    }

    public ItemPedido(Peca peca, int quantidade) {
        this.peca = peca;
        this.quantidade = quantidade;
    }

    // ===================== GETTERS =====================
    public Peca getPeca() {
        return peca;
    }

    public int getQuantidade() {
        return quantidade;
    }

    // ===================== SETTERS =====================
    public void setPeca(Peca peca) {
        this.peca = peca;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    // ===================== REGRA =====================
    public double getSubtotal() {
        if (peca == null) {
            return 0;
        }
        return peca.getPrecoVenda() * quantidade;
    }
}
