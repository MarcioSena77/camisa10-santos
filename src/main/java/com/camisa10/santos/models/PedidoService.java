package com.camisa10.santos.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    @Autowired
    PedidoDAO pedidoDAO;

    @Autowired
    ProdutoDAO produtoDAO;

    // Monta as linhas do carrinho a partir do que esta na sessao (idProduto -> quantidade)
    // Produtos que foram excluidos nesse meio tempo simplesmente saem do carrinho
    public List<ItemCarrinho> montarCarrinho(Map<Integer, Integer> carrinho) {
        List<ItemCarrinho> itens = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : carrinho.entrySet()) {
            try {
                itens.add(new ItemCarrinho(produtoDAO.obterProduto(e.getKey()), e.getValue()));
            } catch (Exception ex) {
                // produto nao existe mais
            }
        }
        return itens;
    }

    public BigDecimal calcularTotal(List<ItemCarrinho> itens) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho i : itens) {
            total = total.add(i.getSubtotal());
        }
        return total;
    }

    // Conclui a compra: baixa o estoque de cada item e grava o pedido.
    // Se qualquer item nao tiver estoque, nada e gravado (tudo e desfeito pelo @Transactional)
    @Transactional
    public int finalizarCompra(int associadoId, List<ItemCarrinho> itens, FormaPagamento forma) {
        if (itens.isEmpty()) {
            throw new IllegalStateException("Seu carrinho está vazio");
        }
        int pedidoId = pedidoDAO.inserirPedido(associadoId, forma, calcularTotal(itens));
        for (ItemCarrinho i : itens) {
            Produto p = i.getProduto();
            if (!produtoDAO.baixarEstoque(p.getId(), i.getQuantidade())) {
                throw new IllegalStateException("Estoque insuficiente para \"" + p.getNome() + "\". Ajuste a quantidade no carrinho.");
            }
            pedidoDAO.inserirItem(pedidoId, new PedidoItem(p.getId(), p.getNome(), i.getQuantidade(), p.getPreco()));
        }
        return pedidoId;
    }

    // Pedido com seus itens carregados
    public Pedido obterPedido(int id) {
        Pedido pedido = pedidoDAO.obterPedido(id);
        pedido.setItens(pedidoDAO.obterItensPorPedido(id));
        return pedido;
    }

    public BigDecimal totalVendas() {
        return pedidoDAO.totalVendas();
    }

    public int contarPedidos() {
        return pedidoDAO.contarPedidos();
    }

    public int contarItensVendidos() {
        return pedidoDAO.contarItensVendidos();
    }
}
