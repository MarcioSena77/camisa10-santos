package com.camisa10.santos;

public class Produto {
    private String nome;
    private double preco;
    private TipoProduto tipo;

    public Produto(String nome, double preco, TipoProduto tipo) {
        this.nome = nome;
        this.preco = preco;
        this.tipo = tipo;
    }

    public boolean produtoValido() {
        return nome != null && !nome.equals("") && preco > 0 && tipo != null;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public TipoProduto getTipo() {
        return tipo;
    }
}
