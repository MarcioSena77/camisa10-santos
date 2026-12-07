package com.camisa10.santos.models;

import java.math.BigDecimal;

// Linha do carrinho: produto + quantidade (o carrinho em si fica na sessao como Map<idProduto, quantidade>)
public class ItemCarrinho {
    private Produto produto;
    private int quantidade;

    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }

    public BigDecimal getSubtotal() {
        return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }
}
