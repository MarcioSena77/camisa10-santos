package com.camisa10.santos;

import java.io.Serializable;

public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String senha;
    private PerfilUsuario perfil;

    public Usuario(Long id, String nome, String senha, PerfilUsuario perfil) {
        this.id = id;
        this.nome = nome;
        this.senha = senha;
        this.perfil = perfil;
    }

    public Usuario semSenha() {
        return new Usuario(this.id, this.nome, null, this.perfil);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSenha() {
        return senha;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public boolean isAdmin() {
        return perfil == PerfilUsuario.ADMIN;
    }

    public boolean isTorcedor() {
        return perfil == PerfilUsuario.TORCEDOR;
    }
}
