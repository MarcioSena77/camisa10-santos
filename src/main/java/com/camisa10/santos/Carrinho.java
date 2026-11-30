package com.camisa10.santos;

import java.util.ArrayList;
import java.util.HashMap;

public class Carrinho {
    private ArrayList<Produto> carrinho;

    public Carrinho() {
        this.carrinho = new ArrayList<>();
    }

    public boolean inserir(Produto p) {
        if (p == null || !p.produtoValido()) {
            return false;
        }
        carrinho.add(p);
        return true;
    }

    public Produto remover(int index) {
        if (index < 0 || index >= carrinho.size()) {
            return null;
        }
        return carrinho.remove(index);
    }

    public ArrayList<Produto> getProdutos() {
        return carrinho;
    }

    public double calcularTotal() {
        double total = 0;
        for (Produto p : carrinho) {
            total += p.getPreco();
        }
        return total;
    }

    public HashMap<TipoProduto, Double> calcularTotalPorTipo() {
        HashMap<TipoProduto, Double> hm = new HashMap<>();
        double totalElet = 0, totalEsc = 0, totalAlim = 0;
        for (Produto p : carrinho) {
            switch (p.getTipo()) {
                case ELETRONICO -> totalElet += p.getPreco();
                case ESCRITORIO -> totalEsc += p.getPreco();
                case ALIMENTACAO -> totalAlim += p.getPreco();
            }
        }
        hm.put(TipoProduto.ELETRONICO, totalElet);
        hm.put(TipoProduto.ESCRITORIO, totalEsc);
        hm.put(TipoProduto.ALIMENTACAO, totalAlim);
        return hm;
    }
}
