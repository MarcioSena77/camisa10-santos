package com.camisa10.santos.admin.model;

import com.camisa10.santos.TipoProduto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProdutoAdmin(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        TipoProduto tipo,
        int estoque,
        boolean disponivel,
        LocalDateTime atualizadoEm
) {
}
