package com.camisa10.santos.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;

@Repository
public class ProdutoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT: o id e gerado automaticamente pelo banco (SERIAL)
    public void inserirProduto(Produto p) {
        String sql = "INSERT INTO produto(nome, descricao, preco, estoque, imagem, imagem_verso) VALUES (?, ?, ?, ?, ?, ?)";
        Object[] obj = new Object[6];
        obj[0] = p.getNome();
        obj[1] = p.getDescricao();
        obj[2] = p.getPreco();
        obj[3] = p.getEstoque();
        obj[4] = p.getImagem();
        obj[5] = p.getImagemVerso();
        jdbc.update(sql, obj);
    }

    public Produto obterProduto(int id) {
        Map<String, Object> registro = jdbc.queryForMap("SELECT * FROM produto WHERE id = ?", id);
        return Produto.converterRegistros(registro);
    }

    public List<Produto> obterTodosProdutos() {
        List<Map<String, Object>> listaRegistros = jdbc.queryForList("SELECT * FROM produto ORDER BY id");
        List<Produto> aux = new ArrayList<>();
        for (Map<String, Object> registro : listaRegistros) {
            aux.add(Produto.converterRegistros(registro));
        }
        return aux;
    }

    // UPDATE dos dados do produto. A imagem so muda se vier uma nova (quando for null, mantem a atual)
    public void atualizarProduto(int id, Produto novo) {
        String sql = "UPDATE produto SET nome = ?, descricao = ?, preco = ?, imagem = COALESCE(?, imagem), imagem_verso = COALESCE(?, imagem_verso) WHERE id = ?";
        Object[] obj = new Object[6];
        obj[0] = novo.getNome();
        obj[1] = novo.getDescricao();
        obj[2] = novo.getPreco();
        obj[3] = novo.getImagem();
        obj[4] = novo.getImagemVerso();
        obj[5] = id;
        jdbc.update(sql, obj);
    }

    // UPDATE so do estoque (bloco "Atualizar estoque" do administrador)
    public void atualizarEstoque(int id, int estoque) {
        jdbc.update("UPDATE produto SET estoque = ? WHERE id = ?", estoque, id);
    }

    // Baixa o estoque na compra. So baixa se ainda houver quantidade suficiente.
    // Retorna true se conseguiu (evita vender o que nao tem quando duas pessoas compram juntas)
    public boolean baixarEstoque(int id, int quantidade) {
        int linhas = jdbc.update("UPDATE produto SET estoque = estoque - ? WHERE id = ? AND estoque >= ?", quantidade, id, quantidade);
        return linhas > 0;
    }

    // DELETE: o historico de compras fica (produto_id vira nulo, o nome continua no pedido_item)
    @Transactional
    public void deletarProduto(int id) {
        jdbc.update("UPDATE pedido_item SET produto_id = NULL WHERE produto_id = ?", id);
        jdbc.update("DELETE FROM produto WHERE id = ?", id);
    }

    public int contarProdutos() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM produto", Integer.class);
    }

    public int contarEsgotados() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM produto WHERE estoque <= 0", Integer.class);
    }

    public int contarEstoqueBaixo() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM produto WHERE estoque > 0 AND estoque < ?", Integer.class, Produto.ESTOQUE_BAIXO);
    }
}
