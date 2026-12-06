package com.camisa10.santos.admin.service;

import com.camisa10.santos.admin.model.CompraRegistro;
import com.camisa10.santos.admin.model.MetricasCompraDTO;
import com.camisa10.santos.admin.model.MetricasPorCategoria;
import com.camisa10.santos.admin.model.StatusCompra;
import com.camisa10.santos.admin.repository.CompraRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CompraMetricasService {

    private final CompraRepository compraRepository;

    public CompraMetricasService(CompraRepository compraRepository) {
        this.compraRepository = compraRepository;
    }

    public MetricasCompraDTO calcularMetricasConsolidadas() {
        long totalPedidos = compraRepository.contarTodas();
        long pedidosConcluidos = compraRepository.contarPorStatus(StatusCompra.CONCLUIDA);
        long pedidosPendentes = compraRepository.contarPorStatus(StatusCompra.PENDENTE);
        long pedidosCancelados = compraRepository.contarPorStatus(StatusCompra.CANCELADA);
        long totalItensVendidos = compraRepository.somarItensVendidosConcluidos();

        BigDecimal receitaTotal = compraRepository.somarReceitaConcluida().setScale(2, RoundingMode.HALF_UP);
        BigDecimal ticketMedio = pedidosConcluidos > 0
                ? receitaTotal.divide(BigDecimal.valueOf(pedidosConcluidos), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<MetricasPorCategoria> porCategoria = compraRepository.agruparMetricasPorCategoria();

        return new MetricasCompraDTO(
                totalPedidos,
                pedidosConcluidos,
                pedidosPendentes,
                pedidosCancelados,
                totalItensVendidos,
                receitaTotal,
                ticketMedio,
                porCategoria
        );
    }

    public List<CompraRegistro> listarComprasRecentes() {
        return compraRepository.listarTodas();
    }

    public List<CompraRegistro> listarComprasPorStatus(StatusCompra status) {
        return compraRepository.listarPorStatus(status);
    }
}
