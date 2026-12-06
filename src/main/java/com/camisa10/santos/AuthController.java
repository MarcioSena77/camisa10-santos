package com.camisa10.santos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/entrar")
    public String entrar(@RequestParam(required = false) String saiu,
                         @RequestParam(required = false) String acessoRestrito,
                         @RequestParam(required = false) String motivo,
                         Model model) {
        if ("true".equals(saiu) && !model.containsAttribute("sucesso")) {
            model.addAttribute("sucesso", "Sessão encerrada com sucesso.");
        }
        if ("true".equals(acessoRestrito) && !model.containsAttribute("erro")) {
            model.addAttribute("erro", "Faça login com uma conta de Administrador para acessar o painel administrativo.");
        }
        if ("finalizar-compra".equals(motivo) && !model.containsAttribute("erro")) {
            model.addAttribute("erro", "Faça login na sua conta para finalizar a compra. Seus itens continuam salvos no carrinho.");
        }
        return "entrar";
    }

    @PostMapping("/entrar")
    public String autenticar(@RequestParam String usuario,
                             @RequestParam String senha,
                             HttpServletRequest request,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        UsuarioService.ResultadoAutenticacao resultado = usuarioService.autenticar(usuario, senha);

        if (!resultado.sucesso()) {
            model.addAttribute("erro", resultado.mensagemErro());
            model.addAttribute("usuario", usuario != null ? usuario.trim() : "");
            return "entrar";
        }

        HttpSession sessaoAntiga = request.getSession(false);
        CarrinhoSessao carrinhoAnterior = SessaoUtil.obterCarrinhoSemCriar(sessaoAntiga);
        String destinoPosLogin = SessaoUtil.consumirDestinoPosLogin(sessaoAntiga);
        if (sessaoAntiga != null) {
            sessaoAntiga.invalidate();
        }

        HttpSession novaSessao = request.getSession(true);
        SessaoUtil.salvarUsuarioLogado(novaSessao, resultado.usuario());
        if (carrinhoAnterior != null && !carrinhoAnterior.isVazio()) {
            SessaoUtil.salvarCarrinho(novaSessao, carrinhoAnterior);
        }

        if (resultado.usuario().isAdmin()) {
            redirectAttributes.addFlashAttribute("sucesso",
                    "Bem-vindo ao Painel Administrativo, " + resultado.usuario().getNome() + "!");
            return "redirect:/admin";
        }

        if ("/carrinho".equals(destinoPosLogin)) {
            redirectAttributes.addFlashAttribute("sucesso",
                    "Login realizado! Revise seus itens e clique em Finalizar Compra.");
            return "redirect:/carrinho";
        }

        redirectAttributes.addFlashAttribute("sucesso",
                "Bem-vindo, " + resultado.usuario().getNome() + "!");
        return "redirect:/";
    }

    @GetMapping("/criar-conta")
    public String criarConta() {
        return "criar-conta";
    }

    @PostMapping("/criar-conta")
    public String registrarConta(@RequestParam String nome,
                                 @RequestParam String senha,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        String nomeLimpo = nome != null ? nome.trim() : "";

        if (nomeLimpo.isBlank() || senha == null || senha.isBlank()) {
            model.addAttribute("erro", "Preencha usuário e senha para criar sua conta.");
            model.addAttribute("nome", nomeLimpo);
            return "criar-conta";
        }

        if (nomeLimpo.length() > 100) {
            model.addAttribute("erro", "O nome de usuário deve ter no máximo 100 caracteres.");
            model.addAttribute("nome", nomeLimpo);
            return "criar-conta";
        }

        if (senha.length() < 6) {
            model.addAttribute("erro", "A senha deve ter pelo menos 6 caracteres.");
            model.addAttribute("nome", nomeLimpo);
            return "criar-conta";
        }

        if (usuarioService.nomeJaCadastrado(nomeLimpo)) {
            model.addAttribute("erro", "Este nome de usuário já está em uso. Escolha outro.");
            model.addAttribute("nome", nomeLimpo);
            return "criar-conta";
        }

        usuarioService.cadastrarTorcedor(nomeLimpo, senha);
        redirectAttributes.addFlashAttribute("sucesso",
                "Conta criada com sucesso! Entre com seu usuário e senha.");
        redirectAttributes.addFlashAttribute("usuario", nomeLimpo);
        return "redirect:/entrar";
    }

    @PostMapping("/sair")
    public String sairPost(HttpServletRequest request) {
        SessaoUtil.encerrarSessao(request.getSession(false));
        return "redirect:/?saiu=true";
    }

    @GetMapping("/sair")
    public String sairGet(HttpServletRequest request) {
        SessaoUtil.encerrarSessao(request.getSession(false));
        return "redirect:/?saiu=true";
    }
}
