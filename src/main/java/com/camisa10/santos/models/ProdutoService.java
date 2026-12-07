package com.camisa10.santos.models;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    @Autowired
    ProdutoDAO produtoDAO;

    public void inserirProduto(Produto p) {
        produtoDAO.inserirProduto(p);
    }

    public Produto obterProduto(int id) {
        return produtoDAO.obterProduto(id);
    }

    public List<Produto> obterTodosProdutos() {
        return produtoDAO.obterTodosProdutos();
    }

    public void atualizarProduto(int id, Produto p) {
        produtoDAO.atualizarProduto(id, p);
    }

    // Se o administrador colocar um valor acima de zero, o produto volta a ficar disponivel sozinho
    // (a disponibilidade e calculada a partir do estoque)
    public void atualizarEstoque(int id, int estoque) {
        produtoDAO.atualizarEstoque(id, Math.max(estoque, 0));
    }

    // Exclusao em lote: remove cada produto marcado
    public void deletarProdutos(List<Integer> ids) {
        for (Integer id : ids) {
            produtoDAO.deletarProduto(id);
        }
    }

    public int contarProdutos() {
        return produtoDAO.contarProdutos();
    }

    public int contarEsgotados() {
        return produtoDAO.contarEsgotados();
    }

    public int contarEstoqueBaixo() {
        return produtoDAO.contarEstoqueBaixo();
    }
}
