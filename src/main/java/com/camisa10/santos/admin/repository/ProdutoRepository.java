package com.camisa10.santos.admin.repository;

import com.camisa10.santos.TipoProduto;
import com.camisa10.santos.admin.model.ProdutoAdmin;
import com.camisa10.santos.admin.model.ProdutoRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ProdutoRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<ProdutoAdmin> PRODUTO_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp atualizado = rs.getTimestamp("atualizado_em");
        LocalDateTime atualizadoEm = atualizado != null ? atualizado.toLocalDateTime() : null;
        return new ProdutoAdmin(
                rs.getLong("id"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getBigDecimal("preco"),
                TipoProduto.valueOf(rs.getString("tipo")),
                rs.getInt("estoque"),
                rs.getBoolean("disponivel"),
                atualizadoEm
        );
    };

    public ProdutoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ProdutoAdmin> listarTodos() {
        return jdbcTemplate.query(
                "SELECT id, nome, descricao, preco, tipo, estoque, disponivel, atualizado_em "
                        + "FROM produto_loja ORDER BY id DESC",
                PRODUTO_ROW_MAPPER
        );
    }

    public List<ProdutoAdmin> listarDisponiveis() {
        return jdbcTemplate.query(
                "SELECT id, nome, descricao, preco, tipo, estoque, disponivel, atualizado_em "
                        + "FROM produto_loja WHERE disponivel = TRUE ORDER BY id DESC",
                PRODUTO_ROW_MAPPER
        );
    }

    public Optional<ProdutoAdmin> buscarPorId(Long id) {
        List<ProdutoAdmin> resultado = jdbcTemplate.query(
                "SELECT id, nome, descricao, preco, tipo, estoque, disponivel, atualizado_em "
                        + "FROM produto_loja WHERE id = ?",
                PRODUTO_ROW_MAPPER,
                id
        );
        return resultado.stream().findFirst();
    }

    public ProdutoAdmin inserir(ProdutoRequest dados) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO produto_loja (nome, descricao, preco, tipo, estoque, disponivel, atualizado_em) "
                        + "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP) "
                        + "RETURNING id, nome, descricao, preco, tipo, estoque, disponivel, atualizado_em",
                PRODUTO_ROW_MAPPER,
                dados.nome(),
                dados.descricao(),
                dados.preco(),
                dados.tipo().name(),
                dados.estoque(),
                dados.disponivel()
        );
    }

    public Optional<ProdutoAdmin> atualizar(Long id, ProdutoRequest dados) {
        List<ProdutoAdmin> resultado = jdbcTemplate.query(
                "UPDATE produto_loja "
                        + "SET nome = ?, descricao = ?, preco = ?, tipo = ?, estoque = ?, disponivel = ?, "
                        + "atualizado_em = CURRENT_TIMESTAMP "
                        + "WHERE id = ? "
                        + "RETURNING id, nome, descricao, preco, tipo, estoque, disponivel, atualizado_em",
                PRODUTO_ROW_MAPPER,
                dados.nome(),
                dados.descricao(),
                dados.preco(),
                dados.tipo().name(),
                dados.estoque(),
                dados.disponivel(),
                id
        );
        return resultado.stream().findFirst();
    }

    public boolean excluir(Long id) {
        int afetados = jdbcTemplate.update("DELETE FROM produto_loja WHERE id = ?", id);
        return afetados > 0;
    }

    public long contarTodos() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM produto_loja", Long.class);
        return total != null ? total : 0L;
    }

    public long contarDisponiveis() {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM produto_loja WHERE disponivel = TRUE",
                Long.class
        );
        return total != null ? total : 0L;
    }
}
