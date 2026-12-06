package com.camisa10.santos.admin.repository;

import com.camisa10.santos.TipoProduto;
import com.camisa10.santos.admin.model.CompraRegistro;
import com.camisa10.santos.admin.model.MetricasPorCategoria;
import com.camisa10.santos.admin.model.StatusCompra;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CompraRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<CompraRegistro> COMPRA_ROW_MAPPER = (rs, rowNum) -> {
        Long usuarioId = rs.getObject("usuario_id") != null ? rs.getLong("usuario_id") : null;
        Long produtoId = rs.getObject("produto_id") != null ? rs.getLong("produto_id") : null;
        Timestamp criado = rs.getTimestamp("criado_em");
        LocalDateTime criadoEm = criado != null ? criado.toLocalDateTime() : null;
        return new CompraRegistro(
                rs.getLong("id"),
                usuarioId,
                rs.getString("nome_cliente"),
                produtoId,
                rs.getString("nome_produto"),
                TipoProduto.valueOf(rs.getString("tipo_produto")),
                rs.getInt("quantidade"),
                rs.getBigDecimal("valor_unitario"),
                rs.getBigDecimal("valor_total"),
                StatusCompra.valueOf(rs.getString("status")),
                criadoEm
        );
    };

    private static final RowMapper<MetricasPorCategoria> CATEGORIA_ROW_MAPPER = (rs, rowNum) ->
            new MetricasPorCategoria(
                    TipoProduto.valueOf(rs.getString("tipo_produto")),
                    rs.getLong("quantidade_pedidos"),
                    rs.getLong("itens_vendidos"),
                    rs.getBigDecimal("receita_total")
            );

    public CompraRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CompraRegistro> listarTodas() {
        return jdbcTemplate.query(
                "SELECT id, usuario_id, nome_cliente, produto_id, nome_produto, tipo_produto, "
                        + "quantidade, valor_unitario, valor_total, status, criado_em "
                        + "FROM compra_pedido ORDER BY criado_em DESC, id DESC",
                COMPRA_ROW_MAPPER
        );
    }

    public List<CompraRegistro> listarPorStatus(StatusCompra status) {
        return jdbcTemplate.query(
                "SELECT id, usuario_id, nome_cliente, produto_id, nome_produto, tipo_produto, "
                        + "quantidade, valor_unitario, valor_total, status, criado_em "
                        + "FROM compra_pedido WHERE status = ? ORDER BY criado_em DESC, id DESC",
                COMPRA_ROW_MAPPER,
                status.name()
        );
    }

    public long contarTodas() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM compra_pedido", Long.class);
        return total != null ? total : 0L;
    }

    public long contarPorStatus(StatusCompra status) {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM compra_pedido WHERE status = ?",
                Long.class,
                status.name()
        );
        return total != null ? total : 0L;
    }

    public long somarItensVendidosConcluidos() {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(quantidade), 0) FROM compra_pedido WHERE status = ?",
                Long.class,
                StatusCompra.CONCLUIDA.name()
        );
        return total != null ? total : 0L;
    }

    public BigDecimal somarReceitaConcluida() {
        BigDecimal receita = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(valor_total), 0.00) FROM compra_pedido WHERE status = ?",
                BigDecimal.class,
                StatusCompra.CONCLUIDA.name()
        );
        return receita != null ? receita : BigDecimal.ZERO;
    }

    public List<MetricasPorCategoria> agruparMetricasPorCategoria() {
        return jdbcTemplate.query(
                "SELECT tipo_produto, "
                        + "COUNT(*) AS quantidade_pedidos, "
                        + "COALESCE(SUM(quantidade), 0) AS itens_vendidos, "
                        + "COALESCE(SUM(valor_total), 0.00) AS receita_total "
                        + "FROM compra_pedido "
                        + "WHERE status = ? "
                        + "GROUP BY tipo_produto "
                        + "ORDER BY receita_total DESC",
                CATEGORIA_ROW_MAPPER,
                StatusCompra.CONCLUIDA.name()
        );
    }

    public void registrarCompra(Long usuarioId,
                                String nomeCliente,
                                Long produtoId,
                                String nomeProduto,
                                TipoProduto tipoProduto,
                                int quantidade,
                                BigDecimal valorUnitario,
                                StatusCompra status) {
        BigDecimal valorTotal = valorUnitario.multiply(BigDecimal.valueOf(quantidade));
        jdbcTemplate.update(
                "INSERT INTO compra_pedido "
                        + "(usuario_id, nome_cliente, produto_id, nome_produto, tipo_produto, "
                        + "quantidade, valor_unitario, valor_total, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                usuarioId,
                nomeCliente,
                produtoId,
                nomeProduto,
                tipoProduto.name(),
                quantidade,
                valorUnitario,
                valorTotal,
                status.name()
        );
    }
}
