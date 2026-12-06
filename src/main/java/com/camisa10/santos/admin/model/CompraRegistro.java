package com.camisa10.santos.admin.model;

import com.camisa10.santos.TipoProduto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CompraRegistro(
        Long id,
        Long usuarioId,
        String nomeCliente,
        Long produtoId,
        String nomeProduto,
        TipoProduto tipoProduto,
        int quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal,
        StatusCompra status,
        LocalDateTime criadoEm
) {
}
