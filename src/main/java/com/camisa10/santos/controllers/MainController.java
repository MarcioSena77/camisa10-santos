package com.camisa10.santos.controllers;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.camisa10.santos.models.Associado;
import com.camisa10.santos.models.AssociadoService;
import com.camisa10.santos.models.Estado;
import com.camisa10.santos.models.FormaPagamento;
import com.camisa10.santos.models.ItemCarrinho;
import com.camisa10.santos.models.Pedido;
import com.camisa10.santos.models.PedidoService;
import com.camisa10.santos.models.Produto;
import com.camisa10.santos.models.ProdutoService;
import com.camisa10.santos.models.StatusAssociado;
import com.camisa10.santos.models.Tamanho;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

    // Pasta onde os uploads serao salvos
    private static final String UPLOAD_DIR = "./uploads";

    @Autowired
    AssociadoService associadoService;

    @Autowired
    ProdutoService produtoService;

    @Autowired
    PedidoService pedidoService;

    @Value("${admin.usuario}")
    String adminUsuario;

    @Value("${admin.senha}")
    String adminSenha;

    // ========= PAGINA INICIAL =========
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ========= LOJA =========
    @GetMapping("/loja")
    public String loja(Model model) {
        model.addAttribute("produtos", produtoService.obterTodosProdutos());
        return "loja";
    }

    @GetMapping("/produto/{id}")
    public String produto(@PathVariable int id, Model model) {
        try {
            model.addAttribute("produto", produtoService.obterProduto(id));
        } catch (Exception e) {
            return "redirect:/loja";
        }
        return "produto";
    }

    // ========= CARRINHO (fica na sessao; nao precisa estar logado) =========
    @SuppressWarnings("unchecked")
    private Map<String, Integer> obterCarrinho(HttpSession session) {
        Map<String, Integer> carrinho = (Map<String, Integer>) session.getAttribute("carrinho");
        if (carrinho == null) {
            carrinho = new LinkedHashMap<>();
            session.setAttribute("carrinho", carrinho);
        }
        return carrinho;
    }

    // O tamanho (P, M ou G) e obrigatorio para colocar no carrinho
    @PostMapping("/carrinho/adicionar")
    public String adicionarAoCarrinho(@RequestParam int produtoId, @RequestParam(defaultValue = "1") int quantidade,
            @RequestParam(required = false) String tamanho, HttpSession session) {
        Produto p;
        try {
            p = produtoService.obterProduto(produtoId);
        } catch (Exception e) {
            return "redirect:/loja";
        }
        // Produto sem estoque nao pode ser comprado
        if (!p.isDisponivel() || quantidade < 1) {
            return "redirect:/produto/" + produtoId;
        }
        Tamanho t;
        try {
            t = Tamanho.valueOf(tamanho == null ? "" : tamanho.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return "redirect:/produto/" + produtoId + "?semTamanho=true";
        }
        Map<String, Integer> carrinho = obterCarrinho(session);
        String chave = produtoId + ":" + t.name();
        // quanto desse produto ja esta no carrinho (somando todos os tamanhos)
        int jaNoCarrinho = 0;
        for (Map.Entry<String, Integer> e : carrinho.entrySet()) {
            if (e.getKey().startsWith(produtoId + ":")) {
                jaNoCarrinho += e.getValue();
            }
        }
        int disponivelParaAdicionar = Math.max(p.getEstoque() - jaNoCarrinho, 0); // nunca passa do estoque
        int adicionar = Math.min(quantidade, disponivelParaAdicionar);
        if (adicionar > 0) {
            carrinho.put(chave, carrinho.getOrDefault(chave, 0) + adicionar);
        }
        return "redirect:/carrinho";
    }

    @GetMapping("/carrinho")
    public String carrinho(HttpSession session, Model model) {
        List<ItemCarrinho> itens = pedidoService.montarCarrinho(obterCarrinho(session));
        model.addAttribute("itens", itens);
        model.addAttribute("total", pedidoService.calcularTotal(itens));
        return "carrinho";
    }

    @PostMapping("/carrinho/remover")
    public String removerDoCarrinho(@RequestParam int produtoId, @RequestParam String tamanho, HttpSession session) {
        obterCarrinho(session).remove(produtoId + ":" + tamanho);
        return "redirect:/carrinho";
    }

    // ========= PAGAMENTO (aqui o login passa a ser obrigatorio) =========
    @GetMapping("/pagamento")
    public String pagamento(HttpSession session, Model model) {
        if (session.getAttribute("associadoId") == null) {
            return "redirect:/entrar?retorno=pagamento";
        }
        List<ItemCarrinho> itens = pedidoService.montarCarrinho(obterCarrinho(session));
        if (itens.isEmpty()) {
            return "redirect:/carrinho";
        }
        model.addAttribute("itens", itens);
        model.addAttribute("total", pedidoService.calcularTotal(itens));
        model.addAttribute("formas", FormaPagamento.values());
        return "pagamento";
    }

    @PostMapping("/pagamento")
    public String confirmarPagamento(@RequestParam FormaPagamento formaPagamento, HttpSession session, Model model) {
        Integer associadoId = (Integer) session.getAttribute("associadoId");
        if (associadoId == null) {
            return "redirect:/entrar?retorno=pagamento";
        }
        List<ItemCarrinho> itens = pedidoService.montarCarrinho(obterCarrinho(session));
        try {
            int pedidoId = pedidoService.finalizarCompra(associadoId, itens, formaPagamento);
            session.removeAttribute("carrinho");
            return "redirect:/confirmacao/" + pedidoId;
        } catch (IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("itens", itens);
            model.addAttribute("total", pedidoService.calcularTotal(itens));
            return "carrinho";
        }
    }

    @GetMapping("/confirmacao/{id}")
    public String confirmacao(@PathVariable int id, HttpSession session, Model model) {
        Integer associadoId = (Integer) session.getAttribute("associadoId");
        if (associadoId == null) {
            return "redirect:/entrar";
        }
        try {
            Pedido pedido = pedidoService.obterPedido(id);
            if (pedido.getAssociadoId() != associadoId) { // so o dono ve o pedido
                return "redirect:/";
            }
            model.addAttribute("pedido", pedido);
        } catch (Exception e) {
            return "redirect:/";
        }
        return "confirmacao";
    }

    // ========= LOGIN / CADASTRO DE ASSOCIADO =========
    @GetMapping("/entrar")
    public String entrar(@RequestParam(required = false) String retorno, Model model) {
        model.addAttribute("retorno", retorno);
        return "entrar";
    }

    @PostMapping("/entrar")
    public String entrarPost(@RequestParam String login, @RequestParam String senha,
            @RequestParam(required = false) String retorno, HttpSession session, Model model) {
        Associado a = associadoService.autenticar(login, senha);
        if (a == null) {
            model.addAttribute("erro", "CPF/e-mail ou senha incorretos");
            model.addAttribute("retorno", retorno);
            return "entrar";
        }
        if (a.getStatus() == StatusAssociado.RECUSADO) {
            model.addAttribute("erro", "Seu cadastro não foi aprovado. Entre em contato com a Camisa 10.");
            model.addAttribute("retorno", retorno);
            return "entrar";
        }
        session.setAttribute("associadoId", a.getId());
        session.setAttribute("associadoNome", a.getEmail());
        return "pagamento".equals(retorno) ? "redirect:/pagamento" : "redirect:/";
    }

    @GetMapping("/sair")
    public String sair(HttpSession session) {
        session.removeAttribute("associadoId");
        session.removeAttribute("associadoNome");
        return "redirect:/";
    }

    @GetMapping("/associar")
    public String associar(Model model) {
        Associado a = new Associado();
        a.setPais("Brasil");
        model.addAttribute("associado", a);
        model.addAttribute("estados", Estado.values());
        return "associar";
    }

    @PostMapping("/associar")
    public String associarPost(@ModelAttribute Associado associado, @RequestParam(defaultValue = "") String senha,
            Model model) {
        String erro = associadoService.validarCadastro(associado, senha);
        model.addAttribute("estados", Estado.values());
        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("associado", associado); // devolve o que a pessoa digitou (menos a senha)
            return "associar";
        }
        associadoService.cadastrar(associado, senha);
        model.addAttribute("associado", new Associado());
        model.addAttribute("sucesso", true); // a tela abre o pop-up
        return "associar";
    }

    // ========= UPLOADS =========
    // Procura em ./uploads (enviados pelo admin) e, se nao achar, em static/images
    @GetMapping("/uploads/{nomeArquivo}")
    public ResponseEntity<Resource> uploads(@PathVariable String nomeArquivo) {
        Path base = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        Path arquivo = base.resolve(nomeArquivo).normalize();
        Resource recurso = null;
        if (arquivo.startsWith(base) && Files.exists(arquivo)) {
            recurso = new FileSystemResource(arquivo);
        } else if (!nomeArquivo.contains("..") && !nomeArquivo.contains("/")) {
            ClassPathResource cp = new ClassPathResource("static/images/" + nomeArquivo);
            if (cp.exists()) {
                recurso = cp;
            }
        }
        if (recurso == null) {
            return ResponseEntity.notFound().build();
        }
        String n = nomeArquivo.toLowerCase();
        MediaType tipo = n.endsWith(".png") ? MediaType.IMAGE_PNG
                : n.endsWith(".gif") ? MediaType.IMAGE_GIF
                : n.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(tipo).body(recurso);
    }

    // Salva um MultipartFile em ./uploads e devolve o nome unico (UUID + nome original limpo)
    private String salvarArquivo(MultipartFile arquivo) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String original = arquivo.getOriginalFilename() == null ? "foto" : arquivo.getOriginalFilename();
        String limpo = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String nomeUnico = UUID.randomUUID() + "_" + limpo;
        Files.copy(arquivo.getInputStream(), uploadPath.resolve(nomeUnico));
        return nomeUnico;
    }

    // Resolve a foto do formulario: arquivo enviado tem prioridade; senao usa a URL/caminho digitado; senao null
    private String resolverFoto(MultipartFile arquivo, String url) throws IOException {
        if (arquivo != null && !arquivo.isEmpty()) {
            String tipo = arquivo.getContentType();
            if (tipo == null || !tipo.startsWith("image/")) {
                throw new IOException("O arquivo da foto precisa ser uma imagem");
            }
            return salvarArquivo(arquivo);
        }
        if (url != null && !url.isBlank()) {
            return url.trim();
        }
        return null;
    }

    // ========= ADMINISTRADOR =========
    private boolean ehAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("admin"));
    }

    @GetMapping("/admin/login")
    public String adminLogin(HttpSession session) {
        return ehAdmin(session) ? "redirect:/admin" : "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLoginPost(@RequestParam String usuario, @RequestParam String senha, HttpSession session,
            Model model) {
        if (adminUsuario.equals(usuario) && adminSenha.equals(senha)) {
            session.setAttribute("admin", true);
            return "redirect:/admin";
        }
        model.addAttribute("erro", "Usuário ou senha incorretos");
        return "admin-login";
    }

    @GetMapping("/admin/sair")
    public String adminSair(HttpSession session) {
        session.removeAttribute("admin");
        return "redirect:/";
    }

    // Aba "Principal": so um resumo rapido
    @GetMapping("/admin")
    public String adminPrincipal(HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("aba", "principal");
        model.addAttribute("totalVendas", pedidoService.totalVendas());
        model.addAttribute("qtdPedidos", pedidoService.contarPedidos());
        model.addAttribute("itensVendidos", pedidoService.contarItensVendidos());
        model.addAttribute("totalAssociados", associadoService.contarAssociados());
        model.addAttribute("pendentes", associadoService.contarPorStatus(StatusAssociado.PENDENTE));
        model.addAttribute("totalProdutos", produtoService.contarProdutos());
        model.addAttribute("esgotados", produtoService.contarEsgotados());
        model.addAttribute("estoqueBaixo", produtoService.contarEstoqueBaixo());
        return "admin-principal";
    }

    // Aba "Produtos"
    @GetMapping("/admin/produtos")
    public String adminProdutos(HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("aba", "produtos");
        model.addAttribute("produtos", produtoService.obterTodosProdutos());
        return "admin-produtos";
    }

    @GetMapping("/admin/produtos/novo")
    public String adminProdutoNovo(HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("aba", "produtos");
        model.addAttribute("produto", new Produto());
        return "admin-produto-novo";
    }

    @PostMapping("/admin/produtos/novo")
    public String adminProdutoNovoPost(@ModelAttribute Produto produto,
            @RequestParam(value = "fotoArquivo", required = false) MultipartFile fotoArquivo,
            @RequestParam(value = "fotoUrl", required = false) String fotoUrl,
            HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        try {
            if (produto.getNome() == null || produto.getNome().isBlank() || produto.getPreco() == null
                    || produto.getPreco().compareTo(BigDecimal.ZERO) < 0 || produto.getEstoque() < 0) {
                throw new IllegalArgumentException("Informe nome, preço e quantidade em estoque válidos");
            }
            produto.setImagem(resolverFoto(fotoArquivo, fotoUrl));
            produtoService.inserirProduto(produto); // o id e gerado pelo banco
            return "redirect:/admin/produtos";
        } catch (IllegalArgumentException | IOException e) {
            model.addAttribute("aba", "produtos");
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produto", produto);
            return "admin-produto-novo";
        }
    }

    // Exclusao em lote (caixinhas marcadas)
    @PostMapping("/admin/produtos/excluir")
    public String adminProdutosExcluir(@RequestParam(required = false) List<Integer> ids, HttpSession session) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        if (ids != null && !ids.isEmpty()) {
            produtoService.deletarProdutos(ids);
        }
        return "redirect:/admin/produtos";
    }

    @GetMapping("/admin/produto/{id}/editar")
    public String adminProdutoEditar(@PathVariable int id, HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        try {
            model.addAttribute("produto", produtoService.obterProduto(id));
        } catch (Exception e) {
            return "redirect:/admin/produtos";
        }
        model.addAttribute("aba", "produtos");
        return "admin-produto-editar";
    }

    @PostMapping("/admin/produto/{id}/editar")
    public String adminProdutoEditarPost(@PathVariable int id, @ModelAttribute Produto produto,
            @RequestParam(value = "fotoArquivo", required = false) MultipartFile fotoArquivo,
            @RequestParam(value = "fotoUrl", required = false) String fotoUrl,
            HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        try {
            if (produto.getNome() == null || produto.getNome().isBlank() || produto.getPreco() == null
                    || produto.getPreco().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Informe nome e preço válidos");
            }
            produto.setImagem(resolverFoto(fotoArquivo, fotoUrl)); // null = mantem a foto atual
            produto.setImagemVerso(null);
            produtoService.atualizarProduto(id, produto);
            return "redirect:/admin/produtos";
        } catch (IllegalArgumentException | IOException e) {
            model.addAttribute("aba", "produtos");
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produto", produtoService.obterProduto(id));
            return "admin-produto-editar";
        }
    }

    // Bloco "Atualizar estoque"
    @PostMapping("/admin/produto/{id}/estoque")
    public String adminAtualizarEstoque(@PathVariable int id, @RequestParam int estoque, HttpSession session) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        produtoService.atualizarEstoque(id, estoque);
        return "redirect:/admin/produto/" + id + "/editar?estoqueOk=true";
    }

    // Aba "Associados"
    @GetMapping("/admin/associados")
    public String adminAssociados(HttpSession session, Model model) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("aba", "associados");
        model.addAttribute("associados", associadoService.obterTodosAssociados());
        return "admin-associados";
    }

    @PostMapping("/admin/associado/{id}/status")
    public String adminAssociadoStatus(@PathVariable int id, @RequestParam StatusAssociado status,
            HttpSession session) {
        if (!ehAdmin(session)) return "redirect:/admin/login";
        associadoService.atualizarStatus(id, status);
        return "redirect:/admin/associados";
    }
}
