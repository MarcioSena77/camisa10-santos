package com.camisa10.santos;

import com.camisa10.santos.admin.model.OperacaoAdminException;
import com.camisa10.santos.admin.model.ProdutoAdmin;
import com.camisa10.santos.admin.model.StatusCompra;
import com.camisa10.santos.admin.repository.CompraRepository;
import com.camisa10.santos.admin.service.ProdutoAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LojaCarrinhoController {

    private final ProdutoAdminService produtoAdminService;
    private final CompraRepository compraRepository;

    public LojaCarrinhoController(ProdutoAdminService produtoAdminService,
                                  CompraRepository compraRepository) {
        this.produtoAdminService = produtoAdminService;
        this.compraRepository = compraRepository;
    }

    @GetMapping("/produtos")
    public String listarProdutos(Model model) {
        List<ProdutoAdmin> produtos = produtoAdminService.listarDisponiveis();
        model.addAttribute("produtos", produtos);
        return "produtos";
    }

    @GetMapping("/carrinho")
    public String exibirCarrinho(HttpServletRequest request, Model model) {
        CarrinhoSessao carrinho = SessaoUtil.obterCarrinhoSemCriar(request);
        List<ItemCarrinho> itens = carrinho != null ? carrinho.getItens() : Collections.emptyList();
        BigDecimal total = carrinho != null ? carrinho.getTotalGeral() : BigDecimal.ZERO;
        boolean vazio = carrinho == null || carrinho.isVazio();

        model.addAttribute("itensCarrinho", itens);
        model.addAttribute("totalCarrinho", total);
        model.addAttribute("carrinhoVazio", vazio);
        return "carrinho";
    }

    @PostMapping("/carrinho/adicionar")
    public String adicionarAoCarrinho(@RequestParam Long produtoId,
                                      @RequestParam(defaultValue = "1") int quantidade,
                                      @RequestParam(required = false) String origem,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        if (quantidade <= 0) {
            redirectAttributes.addFlashAttribute("erro", "Informe uma quantidade válida.");
            return redirecionarOrigem(origem);
        }

        try {
            ProdutoAdmin produto = produtoAdminService.buscarPorId(produtoId);
            if (!produto.disponivel()) {
                redirectAttributes.addFlashAttribute("erro", "Este produto não está disponível no momento.");
                return redirecionarOrigem(origem);
            }

            CarrinhoSessao carrinho = SessaoUtil.obterOuCriarCarrinho(request);
            carrinho.adicionar(produto, quantidade);
            redirectAttributes.addFlashAttribute("sucesso",
                    "Produto \"" + produto.nome() + "\" adicionado ao carrinho!");
        } catch (OperacaoAdminException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }

        return redirecionarOrigem(origem);
    }

    @PostMapping("/carrinho/remover")
    public String removerDoCarrinho(@RequestParam Long produtoId,
                                    HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        CarrinhoSessao carrinho = SessaoUtil.obterCarrinhoSemCriar(request);
        if (carrinho != null && carrinho.remover(produtoId)) {
            redirectAttributes.addFlashAttribute("sucesso", "Item removido do carrinho.");
        }
        return "redirect:/carrinho";
    }

    @PostMapping("/carrinho/limpar")
    public String limparCarrinho(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        CarrinhoSessao carrinho = SessaoUtil.obterCarrinhoSemCriar(request);
        if (carrinho != null) {
            carrinho.limpar();
        }
        redirectAttributes.addFlashAttribute("sucesso", "Carrinho esvaziado.");
        return "redirect:/carrinho";
    }

    @PostMapping("/carrinho/finalizar")
    public String finalizarCompra(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        Usuario usuarioLogado = SessaoUtil.obterUsuarioLogado(request);
        if (usuarioLogado == null) {
            SessaoUtil.salvarDestinoPosLogin(request, "/carrinho");
            redirectAttributes.addFlashAttribute("erro",
                    "Faça login na sua conta para finalizar a compra. Seus itens continuam salvos no carrinho.");
            return "redirect:/entrar?motivo=finalizar-compra";
        }

        CarrinhoSessao carrinho = SessaoUtil.obterCarrinhoSemCriar(request);
        if (carrinho == null || carrinho.isVazio()) {
            redirectAttributes.addFlashAttribute("erro",
                    "Seu carrinho está vazio. Adicione produtos antes de finalizar a compra.");
            return "redirect:/carrinho";
        }

        List<ItemCarrinho> itens = carrinho.getItens();
        BigDecimal totalCompra = carrinho.getTotalGeral();
        int totalItens = carrinho.getQuantidadeTotalItens();

        for (ItemCarrinho item : itens) {
            compraRepository.registrarCompra(
                    usuarioLogado.getId(),
                    usuarioLogado.getNome(),
                    item.getProdutoId(),
                    item.getNome(),
                    item.getTipo(),
                    item.getQuantidade(),
                    item.getPrecoUnitario(),
                    StatusCompra.CONCLUIDA
            );
        }

        carrinho.limpar();

        NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        redirectAttributes.addFlashAttribute("sucesso",
                "Compra finalizada com sucesso! " + totalItens + " item(ns) registrado(s) no total de "
                        + moeda.format(totalCompra) + ".");
        return "redirect:/carrinho";
    }

    private String redirecionarOrigem(String origem) {
        if ("carrinho".equals(origem)) {
            return "redirect:/carrinho";
        }
        return "redirect:/produtos";
    }
}
