package com.camisa10.santos.admin.model;

public enum StatusAssinatura {
    PENDENTE("Pendente"),
    APROVADA("Aprovada"),
    RECUSADA("Recusada");

    private final String descricao;

    StatusAssinatura(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeTransicionarPara(StatusAssinatura destino) {
        if (destino == null) {
            return false;
        }
        return this == PENDENTE && (destino == APROVADA || destino == RECUSADA);
    }

    public static StatusAssinatura fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return StatusAssinatura.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
