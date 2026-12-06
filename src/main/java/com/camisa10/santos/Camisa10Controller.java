package com.camisa10.santos;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class Camisa10Controller {

    private final JdbcTemplate jdbcTemplate;

    public Camisa10Controller(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

<<<<<<< HEAD
    private void carregarProdutosDoBanco() {
        carrinho.getProdutos().clear();
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(
        "SELECT nome, preco, tipo FROM produto_loja ORDER BY id"
=======
    private Carrinho carregarCarrinhoDoBanco() {
        Carrinho carrinho = new Carrinho();
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(
                "SELECT nome, preco, tipo FROM produto_loja ORDER BY id"
>>>>>>> bb79de8 (Implementa autenticacao por sessao, perfis, painel admin e fluxo de carrinho)
        );
        for (Map<String, Object> linha : linhas) {
            String nome = (String) linha.get("nome");
            double preco = ((Number) linha.get("preco")).doubleValue();
            TipoProduto tipo = TipoProduto.valueOf((String) linha.get("tipo"));
            carrinho.inserir(new Produto(nome, preco, tipo));
        }
        return carrinho;
    }

<<<<<<< HEAD
    @GetMapping("/")
    public String index(Model model) {
        carregarProdutosDoBanco();
       List<Map<String, Object>> interacoes = jdbcTemplate.queryForList(
        "SELECT nome_torcedor, mensagem FROM interacao_torcedor ORDER BY id DESC"
);
=======
    private void preencherDadosLojaEInteracoes(Model model) {
        Carrinho carrinho = carregarCarrinhoDoBanco();
        List<Map<String, Object>> interacoes = jdbcTemplate.queryForList(
                "SELECT nome_torcedor, mensagem FROM interacao_torcedor ORDER BY id DESC"
        );
>>>>>>> bb79de8 (Implementa autenticacao por sessao, perfis, painel admin e fluxo de carrinho)
        model.addAttribute("produtos", carrinho.getProdutos());
        model.addAttribute("totalCarrinho", carrinho.calcularTotal());
        model.addAttribute("totaisPorTipo", carrinho.calcularTotalPorTipo());
        model.addAttribute("interacoes", interacoes);
        model.addAttribute("tiposProduto", TipoProduto.values());
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String saiu, Model model) {
        List<Map<String, Object>> interacoes = jdbcTemplate.queryForList(
                "SELECT nome_torcedor, mensagem FROM interacao_torcedor ORDER BY id DESC"
        );
        model.addAttribute("interacoes", interacoes);
        if ("true".equals(saiu)) {
            model.addAttribute("avisoSessao", "Você saiu da sua conta com sucesso.");
        }
        return "index";
    }

    @GetMapping("/torcedor")
    public String areaTorcedor(@RequestParam(required = false) String acessoNegado,
                               HttpServletRequest request,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Usuario logado = SessaoUtil.obterUsuarioLogado(request);
        if (logado == null) {
            redirectAttributes.addFlashAttribute("erro",
                    "Faça login como Membro da Torcida para acessar sua área.");
            return "redirect:/entrar";
        }
        if ("admin".equals(acessoNegado) && !model.containsAttribute("erro")) {
            model.addAttribute("erro", "Acesso negado: o painel administrativo é restrito a Administradores.");
        }
        preencherDadosLojaEInteracoes(model);
        return "torcedor";
    }

    @GetMapping("/p1")
    public String p1(Model model) {
        List<Map<String, Object>> torcedores = jdbcTemplate.queryForList(
                "SELECT nome, cpf, logradouro, cep, estado FROM torcedor ORDER BY id DESC"
        );
        model.addAttribute("torcedores", torcedores);
        model.addAttribute("estados", Estado.values());
        return "p1";
    }

    @GetMapping("/blusa")
    public String detalheBlusa(
            @RequestParam(defaultValue = "Blusa Oficial Camisa 10") String nome,
            @RequestParam(defaultValue = "129.90") String preco,
            @RequestParam(defaultValue = "ELETRONICO") String tipo,
            Model model) {
        model.addAttribute("nome", nome);
        model.addAttribute("preco", preco);
        model.addAttribute("tipo", tipo);
        return "detalhe";
    }

    @PostMapping("/relacionamento/interagir")
    public String interagir(@RequestParam String nomeTorcedor,
                            @RequestParam String mensagem,
                            @RequestParam(required = false) String origem,
                            RedirectAttributes redirectAttributes) {
        if (nomeTorcedor != null && !nomeTorcedor.isBlank() && mensagem != null && !mensagem.isBlank()) {
            jdbcTemplate.update(
                    "INSERT INTO interacao_torcedor (nome_torcedor, mensagem) VALUES (?, ?)",
                    nomeTorcedor.trim(),
                    mensagem.trim()
            );
            if ("torcedor".equals(origem)) {
                redirectAttributes.addFlashAttribute("sucesso", "Interação registrada com sucesso!");
                return "redirect:/torcedor";
            }
        }
        return "redirect:/";
    }

    @PostMapping("/ecommerce/adicionar")
    public String adicionarProduto(@RequestParam String nome,
                                   @RequestParam double preco,
                                   @RequestParam TipoProduto tipo,
                                   @RequestParam(required = false) String origem,
                                   RedirectAttributes redirectAttributes) {
        Produto novo = new Produto(nome != null ? nome.trim() : "", preco, tipo);
        if (novo.produtoValido()) {
            jdbcTemplate.update(
                    "INSERT INTO produto_loja (nome, preco, tipo) VALUES (?, ?, ?)",
                    novo.getNome(),
                    novo.getPreco(),
                    novo.getTipo().name()
            );
            if ("torcedor".equals(origem)) {
                redirectAttributes.addFlashAttribute("sucesso", "Produto adicionado ao carrinho!");
                return "redirect:/torcedor";
            }
        }
        return "redirect:/";
    }

    @PostMapping("/torcedores/cadastrar")
    public String cadastrarTorcedor(@RequestParam String nome,
                                    @RequestParam String cpf,
                                    @RequestParam String logradouro,
                                    @RequestParam String cep,
                                    @RequestParam Estado estado) {
        if (nome != null && !nome.isBlank() && cpf != null && !cpf.isBlank()) {
            jdbcTemplate.update(
                    "INSERT INTO torcedor (nome, cpf, logradouro, cep, estado) VALUES (?, ?, ?, ?, ?)",
                    nome.trim(),
                    cpf.trim(),
                    logradouro.trim(),
                    cep.trim(),
                    estado.name()
            );
        }
        return "redirect:/p1";
    }
}