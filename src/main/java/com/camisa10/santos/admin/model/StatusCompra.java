package com.camisa10.santos.admin.model;

public enum StatusCompra {
    CONCLUIDA("Concluída"),
    PENDENTE("Pendente"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusCompra(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
