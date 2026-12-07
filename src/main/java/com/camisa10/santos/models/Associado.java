package com.camisa10.santos.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

// POJO - Plain Old Java Object
public class Associado {
    private int id;
    private String cpf;
    private String email;
    private String senha;      // no banco fica o hash
    private String telefone;
    private String pais;
    private String endereco;
    private String numero;
    private String complemento;
    private String bairro;
    private Estado estado;
    private String cidade;
    private boolean aceitouTermo;
    private StatusAssociado status;
    private LocalDateTime dataCadastro;

    public Associado() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public boolean isAceitouTermo() { return aceitouTermo; }
    public void setAceitouTermo(boolean aceitouTermo) { this.aceitouTermo = aceitouTermo; }
    public StatusAssociado getStatus() { return status; }
    public void setStatus(StatusAssociado status) { this.status = status; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    // Mostra o CPF com mascara na tela do administrador
    public String getCpfFormatado() {
        if (cpf == null || cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public String getTelefoneFormatado() {
        if (telefone == null || telefone.length() != 11) return telefone;
        return "(" + telefone.substring(0, 2) + ") " + telefone.substring(2, 7) + "-" + telefone.substring(7);
    }

    // Converte uma linha do banco em objeto
    public static Associado converterRegistros(Map<String, Object> registro) {
        Associado a = new Associado();
        a.setId((Integer) registro.get("id"));
        a.setCpf((String) registro.get("cpf"));
        a.setEmail((String) registro.get("email"));
        a.setSenha((String) registro.get("senha"));
        a.setTelefone((String) registro.get("telefone"));
        a.setPais((String) registro.get("pais"));
        a.setEndereco((String) registro.get("endereco"));
        a.setNumero((String) registro.get("numero"));
        a.setComplemento((String) registro.get("complemento"));
        a.setBairro((String) registro.get("bairro"));
        String uf = (String) registro.get("estado");
        a.setEstado(uf != null ? Estado.valueOf(uf) : null);
        a.setCidade((String) registro.get("cidade"));
        Boolean termo = (Boolean) registro.get("aceitou_termo");
        a.setAceitouTermo(termo != null && termo);
        a.setStatus(StatusAssociado.valueOf((String) registro.get("status")));
        Timestamp ts = (Timestamp) registro.get("data_cadastro");
        a.setDataCadastro(ts != null ? ts.toLocalDateTime() : null);
        return a;
    }
}
