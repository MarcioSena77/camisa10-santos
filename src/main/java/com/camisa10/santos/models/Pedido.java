package com.camisa10.santos.models;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Pedido {
    private int id;
    private int associadoId;
    private FormaPagamento formaPagamento;
    private BigDecimal total;
    private LocalDateTime dataPedido;
    private List<PedidoItem> itens = new ArrayList<>();

    public Pedido() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAssociadoId() { return associadoId; }
    public void setAssociadoId(int associadoId) { this.associadoId = associadoId; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public LocalDateTime getDataPedido() { return dataPedido; }
    public void setDataPedido(LocalDateTime dataPedido) { this.dataPedido = dataPedido; }
    public List<PedidoItem> getItens() { return itens; }
    public void setItens(List<PedidoItem> itens) { this.itens = itens; }

    public static Pedido converterRegistros(Map<String, Object> registro) {
        Pedido p = new Pedido();
        p.setId((Integer) registro.get("id"));
        p.setAssociadoId((Integer) registro.get("associado_id"));
        p.setFormaPagamento(FormaPagamento.valueOf((String) registro.get("forma_pagamento")));
        p.setTotal((BigDecimal) registro.get("total"));
        Timestamp ts = (Timestamp) registro.get("data_pedido");
        p.setDataPedido(ts != null ? ts.toLocalDateTime() : null);
        return p;
    }
}
