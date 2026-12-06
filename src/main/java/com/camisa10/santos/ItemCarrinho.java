package com.camisa10.santos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ItemCarrinho implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long produtoId;
    private final String nome;
    private final BigDecimal precoUnitario;
    private final TipoProduto tipo;
    private int quantidade;

    public ItemCarrinho(Long produtoId, String nome, BigDecimal precoUnitario, TipoProduto tipo, int quantidade) {
        this.produtoId = produtoId;
        this.nome = nome;
        this.precoUnitario = precoUnitario.setScale(2, RoundingMode.HALF_UP);
        this.tipo = tipo;
        this.quantidade = Math.max(1, quantidade);
    }

    public void adicionarQuantidade(int incremento) {
        if (incremento > 0) {
            this.quantidade += incremento;
        }
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public TipoProduto getTipo() {
        return tipo;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
