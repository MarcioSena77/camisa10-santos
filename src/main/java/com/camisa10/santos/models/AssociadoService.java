package com.camisa10.santos.models;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AssociadoService {

    public static final String MSG_CAMPOS = "Não foram preenchidos todos os campos";

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Autowired
    AssociadoDAO associadoDAO;

    // Valida o cadastro. Retorna a mensagem de erro, ou null se estiver tudo certo.
    // Tambem limpa (so numeros) o CPF e o telefone do objeto.
    public String validarCadastro(Associado a, String senha) {
        a.setCpf(somenteNumeros(a.getCpf()));
        a.setTelefone(somenteNumeros(a.getTelefone()));
        a.setEmail(a.getEmail() == null ? "" : a.getEmail().trim());

        // Complemento e opcional (nem todo endereco tem)
        if (vazio(a.getCpf()) || vazio(a.getEmail()) || vazio(senha) || vazio(a.getTelefone())
                || vazio(a.getPais()) || vazio(a.getEndereco()) || vazio(a.getNumero())
                || vazio(a.getBairro()) || a.getEstado() == null || vazio(a.getCidade())) {
            return MSG_CAMPOS;
        }
        if (!cpfValido(a.getCpf())) {
            return "CPF inválido";
        }
        if (!EMAIL.matcher(a.getEmail()).matches()) {
            return "E-mail inválido";
        }
        if (senha.length() < 8) {
            return "A senha deve ter no mínimo 8 caracteres";
        }
        // DDD com 2 numeros (nao comeca com 0) + 9 numeros = 11 digitos
        if (a.getTelefone().length() != 11 || a.getTelefone().startsWith("0")) {
            return "Telefone celular inválido: informe o DDD (2 números) e mais 9 números";
        }
        if (!a.isAceitouTermo()) {
            return "É necessário aceitar o termo de cobrança mensal para finalizar o cadastro";
        }
        if (associadoDAO.existeCpf(a.getCpf())) {
            return "Já existe um cadastro com este CPF";
        }
        if (associadoDAO.existeEmail(a.getEmail())) {
            return "Já existe um cadastro com este e-mail";
        }
        return null;
    }

    public void cadastrar(Associado a, String senha) {
        a.setSenha(SenhaUtil.gerarHash(senha));
        associadoDAO.inserirAssociado(a);
    }

    // Retorna o associado se o login/senha conferem, senao null
    public Associado autenticar(String login, String senha) {
        if (vazio(login) || vazio(senha)) {
            return null;
        }
        Associado a = associadoDAO.obterPorEmailOuCpf(login.trim(), somenteNumeros(login));
        if (a == null || !SenhaUtil.conferir(senha, a.getSenha())) {
            return null;
        }
        return a;
    }

    public Associado obterAssociado(int id) {
        return associadoDAO.obterAssociado(id);
    }

    public List<Associado> obterTodosAssociados() {
        return associadoDAO.obterTodosAssociados();
    }

    public void atualizarStatus(int id, StatusAssociado status) {
        associadoDAO.atualizarStatus(id, status);
    }

    public int contarAssociados() {
        return associadoDAO.contarAssociados();
    }

    public int contarPorStatus(StatusAssociado status) {
        return associadoDAO.contarPorStatus(status);
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String somenteNumeros(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    // Confere os dois digitos verificadores do CPF
    private boolean cpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        for (int t = 9; t <= 10; t++) {
            int soma = 0;
            for (int i = 0; i < t; i++) {
                soma += (cpf.charAt(i) - '0') * (t + 1 - i);
            }
            int dv = (soma * 10) % 11 % 10;
            if (dv != cpf.charAt(t) - '0') {
                return false;
            }
        }
        return true;
    }
}
