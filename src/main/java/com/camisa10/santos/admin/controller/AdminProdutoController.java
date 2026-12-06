package com.camisa10.santos.admin.controller;

import com.camisa10.santos.TipoProduto;
import com.camisa10.santos.admin.model.ProdutoAdmin;
import com.camisa10.santos.admin.model.ProdutoRequest;
import com.camisa10.santos.admin.security.AdminGuard;
import com.camisa10.santos.admin.service.ProdutoAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/produtos")
public class AdminProdutoController {

    private final AdminGuard adminGuard;
    private final ProdutoAdminService produtoAdminService;

    public AdminProdutoController(AdminGuard adminGuard, ProdutoAdminService produtoAdminService) {
        this.adminGuard = adminGuard;
        this.produtoAdminService = produtoAdminService;
    }

    @GetMapping
    @ResponseBody
    public ResponseEntity<List<ProdutoAdmin>> listar(
            @RequestParam(defaultValue = "false") boolean somenteDisponiveis,
            HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        List<ProdutoAdmin> produtos = somenteDisponiveis
                ? produtoAdminService.listarDisponiveis()
                : produtoAdminService.listarTodos();
        return ResponseEntity.ok(produtos);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ProdutoAdmin> buscarPorId(@PathVariable Long id, HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(produtoAdminService.buscarPorId(id));
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<ProdutoAdmin> criar(@RequestBody ProdutoRequest body, HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        ProdutoAdmin criado = produtoAdminService.cadastrar(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ProdutoAdmin> atualizar(@PathVariable Long id,
                                                  @RequestBody ProdutoRequest body,
                                                  HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        return ResponseEntity.ok(produtoAdminService.atualizar(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Void> excluir(@PathVariable Long id, HttpServletRequest request) {
        adminGuard.exigirAdmin(request);
        produtoAdminService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/adicionar")
    public String adicionarViaFormulario(@RequestParam String nome,
                                         @RequestParam(required = false, defaultValue = "") String descricao,
                                         @RequestParam BigDecimal preco,
                                         @RequestParam TipoProduto tipo,
                                         @RequestParam(required = false, defaultValue = "0") Integer estoque,
                                         @RequestParam(required = false, defaultValue = "true") Boolean disponivel,
                                         HttpServletRequest request,
                                         RedirectAttributes redirectAttributes) {
        adminGuard.exigirAdmin(request);
        produtoAdminService.cadastrar(new ProdutoRequest(nome, descricao, preco, tipo, estoque, disponivel));
        redirectAttributes.addFlashAttribute("sucesso", "Produto adicionado à loja com sucesso.");
        return "redirect:/admin";
    }

    @PostMapping("/{id}/editar")
    public String editarViaFormulario(@PathVariable Long id,
                                      @RequestParam String nome,
                                      @RequestParam(required = false, defaultValue = "") String descricao,
                                      @RequestParam BigDecimal preco,
                                      @RequestParam TipoProduto tipo,
                                      @RequestParam(required = false, defaultValue = "0") Integer estoque,
                                      @RequestParam(required = false, defaultValue = "false") Boolean disponivel,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        adminGuard.exigirAdmin(request);
        produtoAdminService.atualizar(id, new ProdutoRequest(nome, descricao, preco, tipo, estoque, disponivel));
        redirectAttributes.addFlashAttribute("sucesso", "Produto #" + id + " atualizado com sucesso.");
        return "redirect:/admin";
    }

    @PostMapping("/excluir")
    public String excluirViaFormulario(@RequestParam Long id,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        adminGuard.exigirAdmin(request);
        produtoAdminService.excluir(id);
        redirectAttributes.addFlashAttribute("sucesso", "Produto removido da loja.");
        return "redirect:/admin";
    }
}
