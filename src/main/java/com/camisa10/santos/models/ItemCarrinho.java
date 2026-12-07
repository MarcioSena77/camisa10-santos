package com.camisa10.santos.models;

import java.math.BigDecimal;

// Linha do carrinho: produto + quantidade (o carrinho em si fica na sessao como Map<idProduto, quantidade>)
public class ItemCarrinho {
    private Produto produto;
    private int quantidade;
    private Tamanho tamanho;

    public ItemCarrinho(Produto produto, int quantidade, Tamanho tamanho) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.tamanho = tamanho;
    }

    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public Tamanho getTamanho() { return tamanho; }

    public BigDecimal getSubtotal() {
        return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }
}
