package com.camisa10.santos.admin.controller;

import com.camisa10.santos.Usuario;
import com.camisa10.santos.admin.model.OperacaoAdminException;
import com.camisa10.santos.admin.model.ResumoAssinaturasDTO;
import com.camisa10.santos.admin.model.SocioAssinatura;
import com.camisa10.santos.admin.model.StatusAssinatura;
import com.camisa10.santos.admin.security.AdminGuard;
import com.camisa10.santos.admin.service.SocioAssinaturaService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/socios")
public class AdminSocioController {

    private final AdminGuard adminGuard;
    private final SocioAssinaturaService socioAssinaturaService;

    public AdminSocioController(AdminGuard adminGuard, SocioAssinaturaService socioAssinaturaService) {
        this.adminGuard = adminGuard;
        this.socioAssinaturaService = socioAssinaturaService;
    }

    @GetMapping
    @ResponseBody
    public ResponseEntity<List<SocioAssinatura>> listar(
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        if (status == null || status.isBlank()) {
            return ResponseEntity.ok(socioAssinaturaService.listarTodas());
        }
        StatusAssinatura statusFiltro = StatusAssinatura.fromString(status);
        if (statusFiltro == null) {
            throw OperacaoAdminException.validacao(
                    "Status de assinatura inválido. Use PENDENTE, APROVADA ou RECUSADA."
            );
        }
        return ResponseEntity.ok(socioAssinaturaService.listarPorStatus(statusFiltro));
    }

    @GetMapping("/pendentes")
    @ResponseBody
    public ResponseEntity<List<SocioAssinatura>> listarPendentes(HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(socioAssinaturaService.listarPendentes());
    }

    @GetMapping("/resumo")
    @ResponseBody
    public ResponseEntity<ResumoAssinaturasDTO> obterResumo(HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(socioAssinaturaService.obterResumo());
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<SocioAssinatura> buscarPorId(@PathVariable Long id, HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(socioAssinaturaService.buscarPorId(id));
    }

    @PostMapping("/{id}/autorizar")
    @ResponseBody
    public ResponseEntity<SocioAssinatura> autorizar(@PathVariable Long id,
                                                     @RequestParam(required = false) String observacao,
                                                     HttpServletRequest request) {
        Usuario admin = adminGuard.exigirAdmin(request);
        SocioAssinatura atualizada = socioAssinaturaService.autorizar(id, observacao, admin.getNome());
        return ResponseEntity.ok(atualizada);
    }

    @PostMapping("/{id}/recusar")
    @ResponseBody
    public ResponseEntity<SocioAssinatura> recusar(@PathVariable Long id,
                                                   @RequestParam(required = false) String observacao,
                                                   HttpServletRequest request) {
        Usuario admin = adminGuard.exigirAdmin(request);
        SocioAssinatura atualizada = socioAssinaturaService.recusar(id, observacao, admin.getNome());
        return ResponseEntity.ok(atualizada);
    }

    @PostMapping("/{id}/autorizar-form")
    public String autorizarViaFormulario(@PathVariable Long id,
                                         @RequestParam(required = false) String observacao,
                                         HttpServletRequest request,
                                         RedirectAttributes redirectAttributes) {
        Usuario admin = adminGuard.exigirAdmin(request);
        socioAssinaturaService.autorizar(id, observacao, admin.getNome());
        redirectAttributes.addFlashAttribute("sucesso",
                "Assinatura de sócio-torcedor #" + id + " autorizada com sucesso.");
        return "redirect:/admin";
    }

    @PostMapping("/{id}/recusar-form")
    public String recusarViaFormulario(@PathVariable Long id,
                                       @RequestParam(required = false) String observacao,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        Usuario admin = adminGuard.exigirAdmin(request);
        socioAssinaturaService.recusar(id, observacao, admin.getNome());
        redirectAttributes.addFlashAttribute("sucesso",
                "Assinatura de sócio-torcedor #" + id + " recusada.");
        return "redirect:/admin";
    }
}
