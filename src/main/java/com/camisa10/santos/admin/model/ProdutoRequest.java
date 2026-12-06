package com.camisa10.santos.admin.model;

import com.camisa10.santos.TipoProduto;
import java.math.BigDecimal;

public record ProdutoRequest(
        String nome,
        String descricao,
        BigDecimal preco,
        TipoProduto tipo,
        Integer estoque,
        Boolean disponivel
) {
    public ProdutoRequest normalizado() {
        String nomeLimpo = nome != null ? nome.trim() : "";
        String descricaoLimpa = descricao != null ? descricao.trim() : "";
        int estoqueValido = estoque != null ? estoque : 0;
        boolean disponivelValido = disponivel != null ? disponivel : true;
        return new ProdutoRequest(nomeLimpo, descricaoLimpa, preco, tipo, estoqueValido, disponivelValido);
    }
}
