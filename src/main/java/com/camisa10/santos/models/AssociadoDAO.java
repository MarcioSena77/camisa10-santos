package com.camisa10.santos.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;

@Repository
public class AssociadoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT: o novo associado sempre entra como PENDENTE ate o administrador analisar
    public void inserirAssociado(Associado a) {
        String sql = "INSERT INTO associado(cpf, email, senha, telefone, pais, endereco, numero, complemento, bairro, estado, cidade, aceitou_termo, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[] obj = new Object[13];
        obj[0] = a.getCpf();
        obj[1] = a.getEmail();
        obj[2] = a.getSenha();
        obj[3] = a.getTelefone();
        obj[4] = a.getPais();
        obj[5] = a.getEndereco();
        obj[6] = a.getNumero();
        obj[7] = a.getComplemento();
        obj[8] = a.getBairro();
        obj[9] = a.getEstado().name();
        obj[10] = a.getCidade();
        obj[11] = a.isAceitouTermo();
        obj[12] = StatusAssociado.PENDENTE.name();
        jdbc.update(sql, obj);
    }

    public Associado obterAssociado(int id) {
        Map<String, Object> registro = jdbc.queryForMap("SELECT * FROM associado WHERE id = ?", id);
        return Associado.converterRegistros(registro);
    }

    // Busca por e-mail ou CPF (so numeros). Retorna null se nao achar
    public Associado obterPorEmailOuCpf(String login, String cpfNumeros) {
        List<Map<String, Object>> lista = jdbc.queryForList(
                "SELECT * FROM associado WHERE LOWER(email) = LOWER(?) OR cpf = ?", login, cpfNumeros);
        if (lista.isEmpty()) {
            return null;
        }
        return Associado.converterRegistros(lista.get(0));
    }

    public boolean existeCpf(String cpf) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM associado WHERE cpf = ?", Integer.class, cpf) > 0;
    }

    public boolean existeEmail(String email) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM associado WHERE LOWER(email) = LOWER(?)", Integer.class, email) > 0;
    }

    public List<Associado> obterTodosAssociados() {
        List<Map<String, Object>> listaRegistros = jdbc.queryForList("SELECT * FROM associado ORDER BY data_cadastro DESC");
        List<Associado> aux = new ArrayList<>();
        for (Map<String, Object> registro : listaRegistros) {
            aux.add(Associado.converterRegistros(registro));
        }
        return aux;
    }

    public void atualizarStatus(int id, StatusAssociado status) {
        jdbc.update("UPDATE associado SET status = ? WHERE id = ?", status.name(), id);
    }

    public int contarAssociados() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM associado", Integer.class);
    }

    public int contarPorStatus(StatusAssociado status) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM associado WHERE status = ?", Integer.class, status.name());
    }
}
