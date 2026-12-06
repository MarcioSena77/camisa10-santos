package com.camisa10.santos;

public enum PerfilUsuario {
    ADMIN("Administrador"),
    TORCEDOR("Membro da Torcida");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static PerfilUsuario fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return PerfilUsuario.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
