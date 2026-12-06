package com.camisa10.santos.admin.controller;

import com.camisa10.santos.PerfilUsuario;
import com.camisa10.santos.TipoProduto;
import com.camisa10.santos.Usuario;
import com.camisa10.santos.UsuarioService;
import com.camisa10.santos.admin.model.CompraRegistro;
import com.camisa10.santos.admin.model.MetricasCompraDTO;
import com.camisa10.santos.admin.model.PainelAdminResumoDTO;
import com.camisa10.santos.admin.model.ProdutoAdmin;
import com.camisa10.santos.admin.model.ResumoAssinaturasDTO;
import com.camisa10.santos.admin.model.SocioAssinatura;
import com.camisa10.santos.admin.security.AdminGuard;
import com.camisa10.santos.admin.service.CompraMetricasService;
import com.camisa10.santos.admin.service.ProdutoAdminService;
import com.camisa10.santos.admin.service.SocioAssinaturaService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminPainelController {

    private final AdminGuard adminGuard;
    private final ProdutoAdminService produtoAdminService;
    private final CompraMetricasService compraMetricasService;
    private final SocioAssinaturaService socioAssinaturaService;
    private final UsuarioService usuarioService;
    private final JdbcTemplate jdbcTemplate;

    public AdminPainelController(AdminGuard adminGuard,
                                 ProdutoAdminService produtoAdminService,
                                 CompraMetricasService compraMetricasService,
                                 SocioAssinaturaService socioAssinaturaService,
                                 UsuarioService usuarioService,
                                 JdbcTemplate jdbcTemplate) {
        this.adminGuard = adminGuard;
        this.produtoAdminService = produtoAdminService;
        this.compraMetricasService = compraMetricasService;
        this.socioAssinaturaService = socioAssinaturaService;
        this.usuarioService = usuarioService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public String painelPrincipal(HttpServletRequest request, Model model) {
        adminGuard.exigirAdmin(request);

        MetricasCompraDTO metricasCompra = compraMetricasService.calcularMetricasConsolidadas();
        ResumoAssinaturasDTO resumoAssinaturas = socioAssinaturaService.obterResumo();
        List<SocioAssinatura> assinaturasPendentes = socioAssinaturaService.listarPendentes();
        List<SocioAssinatura> todasAssinaturas = socioAssinaturaService.listarTodas();
        List<ProdutoAdmin> produtos = produtoAdminService.listarTodos();
        List<Usuario> usuarios = usuarioService.listarTodos();
        List<Map<String, Object>> torcedores = jdbcTemplate.queryForList(
                "SELECT id, nome, cpf, logradouro, cep, estado FROM torcedor ORDER BY id DESC"
        );
        List<Map<String, Object>> interacoes = jdbcTemplate.queryForList(
                "SELECT id, nome_torcedor, mensagem FROM interacao_torcedor ORDER BY id DESC"
        );

        BigDecimal totalCatalogoProdutos = produtos.stream()
                .map(ProdutoAdmin::preco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("metricasCompra", metricasCompra);
        model.addAttribute("resumoAssinaturas", resumoAssinaturas);
        model.addAttribute("assinaturasPendentes", assinaturasPendentes);
        model.addAttribute("todasAssinaturas", todasAssinaturas);
        model.addAttribute("produtos", produtos);
        model.addAttribute("totalProdutos", totalCatalogoProdutos);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("torcedores", torcedores);
        model.addAttribute("interacoes", interacoes);
        model.addAttribute("tiposProduto", TipoProduto.values());
        model.addAttribute("perfisUsuario", PerfilUsuario.values());
        return "admin";
    }

    @GetMapping("/resumo")
    @ResponseBody
    public ResponseEntity<PainelAdminResumoDTO> obterResumoConsolidado(HttpServletRequest request) {
        adminGuard.exigirAdmin(request);

        MetricasCompraDTO metricasCompra = compraMetricasService.calcularMetricasConsolidadas();
        ResumoAssinaturasDTO resumoAssinaturas = socioAssinaturaService.obterResumo();
        long totalProdutos = produtoAdminService.contarTodos();
        long totalProdutosDisponiveis = produtoAdminService.contarDisponiveis();
        long totalUsuarios = usuarioService.listarTodos().size();
        long totalTorcedores = contarTabela("torcedor");
        long totalInteracoes = contarTabela("interacao_torcedor");

        PainelAdminResumoDTO resumo = new PainelAdminResumoDTO(
                metricasCompra,
                resumoAssinaturas,
                totalProdutos,
                totalProdutosDisponiveis,
                totalUsuarios,
                totalTorcedores,
                totalInteracoes
        );
        return ResponseEntity.ok(resumo);
    }

    @GetMapping("/metricas")
    @ResponseBody
    public ResponseEntity<MetricasCompraDTO> obterMetricasCompras(HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(compraMetricasService.calcularMetricasConsolidadas());
    }

    @GetMapping("/compras")
    @ResponseBody
    public ResponseEntity<List<CompraRegistro>> listarComprasRecentes(HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(compraMetricasService.listarComprasRecentes());
    }

    @PostMapping("/usuarios/perfil")
    public String alterarPerfilUsuario(@RequestParam Long id,
                                       @RequestParam String perfil,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        Usuario admin = adminGuard.exigirAdmin(request);
        PerfilUsuario novoPerfil = PerfilUsuario.fromString(perfil);
        if (novoPerfil == null) {
            redirectAttributes.addFlashAttribute("erro", "Perfil inválido.");
            return "redirect:/admin";
        }
        if (admin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("erro",
                    "Você não pode alterar o perfil da sua própria conta conectada.");
            return "redirect:/admin";
        }

        usuarioService.atualizarPerfil(id, novoPerfil);
        redirectAttributes.addFlashAttribute("sucesso", "Perfil do usuário atualizado com sucesso.");
        return "redirect:/admin";
    }

    @PostMapping("/usuarios/excluir")
    public String excluirUsuario(@RequestParam Long id,
                                 HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {
        Usuario admin = adminGuard.exigirAdmin(request);
        if (admin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("erro",
                    "Você não pode excluir a própria conta atualmente conectada.");
            return "redirect:/admin";
        }

        usuarioService.excluirPorId(id);
        redirectAttributes.addFlashAttribute("sucesso", "Usuário removido com sucesso.");
        return "redirect:/admin";
    }

    @PostMapping("/torcedores/excluir")
    public String excluirTorcedor(@RequestParam Long id,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        adminGuard.exigirAdmin(request);
        jdbcTemplate.update("DELETE FROM torcedor WHERE id = ?", id);
        redirectAttributes.addFlashAttribute("sucesso", "Cadastro de torcedor removido.");
        return "redirect:/admin";
    }

    @PostMapping("/interacoes/excluir")
    public String excluirInteracao(@RequestParam Long id,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        adminGuard.exigirAdmin(request);
        jdbcTemplate.update("DELETE FROM interacao_torcedor WHERE id = ?", id);
        redirectAttributes.addFlashAttribute("sucesso", "Interação removida com sucesso.");
        return "redirect:/admin";
    }

    private long contarTabela(String tabela) {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + tabela, Long.class);
        return total != null ? total : 0L;
    }
}
