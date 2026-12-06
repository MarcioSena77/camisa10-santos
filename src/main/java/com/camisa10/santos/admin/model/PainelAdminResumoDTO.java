package com.camisa10.santos.admin.model;

public record PainelAdminResumoDTO(
        MetricasCompraDTO metricasCompra,
        ResumoAssinaturasDTO resumoAssinaturas,
        long totalProdutosCadastrados,
        long totalProdutosDisponiveis,
        long totalUsuarios,
        long totalTorcedores,
        long totalInteracoes
) {
}
