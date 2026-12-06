package com.camisa10.santos.admin.service;

import com.camisa10.santos.TipoProduto;
import com.camisa10.santos.admin.model.StatusCompra;
import com.camisa10.santos.admin.repository.CompraRepository;
import com.camisa10.santos.admin.repository.SocioAssinaturaRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class AdminDadosInicializador implements CommandLineRunner {

    private final CompraRepository compraRepository;
    private final SocioAssinaturaRepository socioAssinaturaRepository;

    public AdminDadosInicializador(CompraRepository compraRepository,
                                   SocioAssinaturaRepository socioAssinaturaRepository) {
        this.compraRepository = compraRepository;
        this.socioAssinaturaRepository = socioAssinaturaRepository;
    }

    @Override
    public void run(String... args) {
        if (compraRepository.contarTodas() == 0) {
            compraRepository.registrarCompra(
                    null,
                    "Torcedor Santista",
                    null,
                    "Kit Carregador Alvinegro",
                    TipoProduto.ELETRONICO,
                    2,
                    new BigDecimal("149.90"),
                    StatusCompra.CONCLUIDA
            );
            compraRepository.registrarCompra(
                    null,
                    "Marina Vila Belmiro",
                    null,
                    "Caderno Oficial Camisa 10",
                    TipoProduto.ESCRITORIO,
                    3,
                    new BigDecimal("59.90"),
                    StatusCompra.CONCLUIDA
            );
            compraRepository.registrarCompra(
                    null,
                    "Carlos Alvinegro",
                    null,
                    "Combo Lanche Estádio",
                    TipoProduto.ALIMENTACAO,
                    1,
                    new BigDecimal("45.00"),
                    StatusCompra.PENDENTE
            );
        }

        if (socioAssinaturaRepository.contarTodas() == 0) {
            socioAssinaturaRepository.inserir(
                    null,
                    "Carlos Alvinegro",
                    "carlos.alvinegro@exemplo.com",
                    "12345678901",
                    "Sócio Rei Ouro",
                    "Solicitação aguardando validação cadastral."
            );
            socioAssinaturaRepository.inserir(
                    null,
                    "Marina Vila Belmiro",
                    "marina.vila@exemplo.com",
                    "98765432100",
                    "Sócio Rei Prata",
                    "Nova inscrição enviada pelo portal da torcida."
            );
        }
    }
}
