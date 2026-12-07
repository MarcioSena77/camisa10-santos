package com.camisa10.santos.models;

import java.math.BigDecimal;
import java.util.Map;

public class PedidoItem {
    private int id;
    private int pedidoId;
    private Integer produtoId;   // pode ficar nulo se o produto for excluido depois
    private String nomeProduto;
    private int quantidade;
    private BigDecimal precoUnitario;

    public PedidoItem() {}

    public PedidoItem(Integer produtoId, String nomeProduto, int quantidade, BigDecimal precoUnitario) {
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public int getId() { return id; }
    public int getPedidoId() { return pedidoId; }
    public Integer getProdutoId() { return produtoId; }
    public String getNomeProduto() { return nomeProduto; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public static PedidoItem converterRegistros(Map<String, Object> registro) {
        PedidoItem i = new PedidoItem((Integer) registro.get("produto_id"), (String) registro.get("nome_produto"),
                (Integer) registro.get("quantidade"), (BigDecimal) registro.get("preco_unitario"));
        i.id = (Integer) registro.get("id");
        i.pedidoId = (Integer) registro.get("pedido_id");
        return i;
    }
}
