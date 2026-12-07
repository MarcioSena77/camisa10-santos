package com.camisa10.santos.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;

@Repository
public class PedidoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT que ja devolve o id gerado (RETURNING do PostgreSQL)
    public int inserirPedido(int associadoId, FormaPagamento forma, BigDecimal total) {
        String sql = "INSERT INTO pedido(associado_id, forma_pagamento, total) VALUES (?, ?, ?) RETURNING id";
        return jdbc.queryForObject(sql, Integer.class, associadoId, forma.name(), total);
    }

    public void inserirItem(int pedidoId, PedidoItem item) {
        String sql = "INSERT INTO pedido_item(pedido_id, produto_id, nome_produto, quantidade, preco_unitario, tamanho) VALUES (?, ?, ?, ?, ?, ?)";
        Object[] obj = new Object[6];
        obj[0] = pedidoId;
        obj[1] = item.getProdutoId();
        obj[2] = item.getNomeProduto();
        obj[3] = item.getQuantidade();
        obj[4] = item.getPrecoUnitario();
        obj[5] = item.getTamanho();
        jdbc.update(sql, obj);
    }

    public Pedido obterPedido(int id) {
        Map<String, Object> registro = jdbc.queryForMap("SELECT * FROM pedido WHERE id = ?", id);
        return Pedido.converterRegistros(registro);
    }

    public List<PedidoItem> obterItensPorPedido(int pedidoId) {
        List<Map<String, Object>> listaRegistros = jdbc.queryForList("SELECT * FROM pedido_item WHERE pedido_id = ? ORDER BY id", pedidoId);
        List<PedidoItem> aux = new ArrayList<>();
        for (Map<String, Object> registro : listaRegistros) {
            aux.add(PedidoItem.converterRegistros(registro));
        }
        return aux;
    }

    public BigDecimal totalVendas() {
        return jdbc.queryForObject("SELECT COALESCE(SUM(total), 0) FROM pedido", BigDecimal.class);
    }

    public int contarPedidos() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM pedido", Integer.class);
    }

    public int contarItensVendidos() {
        return jdbc.queryForObject("SELECT COALESCE(SUM(quantidade), 0) FROM pedido_item", Integer.class);
    }
}
