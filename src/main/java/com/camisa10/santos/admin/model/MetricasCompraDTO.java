package com.camisa10.santos.admin.model;

import java.math.BigDecimal;
import java.util.List;

public record MetricasCompraDTO(
        long totalPedidos,
        long pedidosConcluidos,
        long pedidosPendentes,
        long pedidosCancelados,
        long totalItensVendidos,
        BigDecimal receitaTotal,
        BigDecimal ticketMedio,
        List<MetricasPorCategoria> porCategoria
) {
}
