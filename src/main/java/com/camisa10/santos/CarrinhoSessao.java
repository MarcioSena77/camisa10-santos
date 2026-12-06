package com.camisa10.santos;

import com.camisa10.santos.admin.model.ProdutoAdmin;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CarrinhoSessao implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, ItemCarrinho> itens = new LinkedHashMap<>();

    public void adicionar(ProdutoAdmin produto, int quantidade) {
        if (produto == null || produto.id() == null || quantidade <= 0) {
            return;
        }
        ItemCarrinho existente = itens.get(produto.id());
        if (existente != null) {
            existente.adicionarQuantidade(quantidade);
        } else {
            itens.put(
                    produto.id(),
                    new ItemCarrinho(produto.id(), produto.nome(), produto.preco(), produto.tipo(), quantidade)
            );
        }
    }

    public boolean remover(Long produtoId) {
        if (produtoId == null) {
            return false;
        }
        return itens.remove(produtoId) != null;
    }

    public void limpar() {
        itens.clear();
    }

    public List<ItemCarrinho> getItens() {
        return new ArrayList<>(itens.values());
    }

    public boolean isVazio() {
        return itens.isEmpty();
    }

    public int getQuantidadeTotalItens() {
        int total = 0;
        for (ItemCarrinho item : itens.values()) {
            total += item.getQuantidade();
        }
        return total;
    }

    public BigDecimal getTotalGeral() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : itens.values()) {
            total = total.add(item.getSubtotal());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
