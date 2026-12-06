package com.camisa10.santos.admin.repository;

import com.camisa10.santos.admin.model.SocioAssinatura;
import com.camisa10.santos.admin.model.StatusAssinatura;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class SocioAssinaturaRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<SocioAssinatura> ASSINATURA_ROW_MAPPER = (rs, rowNum) -> {
        Long usuarioId = rs.getObject("usuario_id") != null ? rs.getLong("usuario_id") : null;
        Timestamp solicitado = rs.getTimestamp("solicitado_em");
        Timestamp avaliado = rs.getTimestamp("avaliado_em");
        LocalDateTime solicitadoEm = solicitado != null ? solicitado.toLocalDateTime() : null;
        LocalDateTime avaliadoEm = avaliado != null ? avaliado.toLocalDateTime() : null;
        return new SocioAssinatura(
                rs.getLong("id"),
                usuarioId,
                rs.getString("nome_solicitante"),
                rs.getString("email_solicitante"),
                rs.getString("cpf"),
                rs.getString("plano"),
                StatusAssinatura.valueOf(rs.getString("status")),
                rs.getString("observacao"),
                solicitadoEm,
                avaliadoEm,
                rs.getString("avaliado_por")
        );
    };

    public SocioAssinaturaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SocioAssinatura> listarTodas() {
        return jdbcTemplate.query(
                "SELECT id, usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, "
                        + "observacao, solicitado_em, avaliado_em, avaliado_por "
                        + "FROM socio_assinatura ORDER BY solicitado_em DESC, id DESC",
                ASSINATURA_ROW_MAPPER
        );
    }

    public List<SocioAssinatura> listarPorStatus(StatusAssinatura status) {
        return jdbcTemplate.query(
                "SELECT id, usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, "
                        + "observacao, solicitado_em, avaliado_em, avaliado_por "
                        + "FROM socio_assinatura WHERE status = ? ORDER BY solicitado_em ASC, id ASC",
                ASSINATURA_ROW_MAPPER,
                status.name()
        );
    }

    public Optional<SocioAssinatura> buscarPorId(Long id) {
        List<SocioAssinatura> resultado = jdbcTemplate.query(
                "SELECT id, usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, "
                        + "observacao, solicitado_em, avaliado_em, avaliado_por "
                        + "FROM socio_assinatura WHERE id = ?",
                ASSINATURA_ROW_MAPPER,
                id
        );
        return resultado.stream().findFirst();
    }

    public SocioAssinatura inserir(Long usuarioId,
                                   String nomeSolicitante,
                                   String emailSolicitante,
                                   String cpf,
                                   String plano,
                                   String observacao) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO socio_assinatura "
                        + "(usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, observacao) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                        + "RETURNING id, usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, "
                        + "observacao, solicitado_em, avaliado_em, avaliado_por",
                ASSINATURA_ROW_MAPPER,
                usuarioId,
                nomeSolicitante,
                emailSolicitante,
                cpf,
                plano,
                StatusAssinatura.PENDENTE.name(),
                observacao != null ? observacao : ""
        );
    }

    public Optional<SocioAssinatura> atualizarStatus(Long id,
                                                     StatusAssinatura novoStatus,
                                                     String observacao,
                                                     String avaliadoPor) {
        List<SocioAssinatura> resultado = jdbcTemplate.query(
                "UPDATE socio_assinatura "
                        + "SET status = ?, observacao = ?, avaliado_em = CURRENT_TIMESTAMP, avaliado_por = ? "
                        + "WHERE id = ? "
                        + "RETURNING id, usuario_id, nome_solicitante, email_solicitante, cpf, plano, status, "
                        + "observacao, solicitado_em, avaliado_em, avaliado_por",
                ASSINATURA_ROW_MAPPER,
                novoStatus.name(),
                observacao != null ? observacao : "",
                avaliadoPor,
                id
        );
        return resultado.stream().findFirst();
    }

    public long contarTodas() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM socio_assinatura", Long.class);
        return total != null ? total : 0L;
    }

    public long contarPorStatus(StatusAssinatura status) {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM socio_assinatura WHERE status = ?",
                Long.class,
                status.name()
        );
        return total != null ? total : 0L;
    }
}
