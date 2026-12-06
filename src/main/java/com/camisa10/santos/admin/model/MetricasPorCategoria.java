package com.camisa10.santos.admin.model;

import com.camisa10.santos.TipoProduto;
import java.math.BigDecimal;

public record MetricasPorCategoria(
        TipoProduto tipo,
        long quantidadePedidos,
        long itensVendidos,
        BigDecimal receitaTotal
) {
}
