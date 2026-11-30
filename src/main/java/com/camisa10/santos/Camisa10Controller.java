package com.camisa10.santos;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class Camisa10Controller {

    private final JdbcTemplate jdbcTemplate;
    private final Carrinho carrinho = new Carrinho();

    public Camisa10Controller(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        carregarProdutosDoBanco();
    }

    private void carregarProdutosDoBanco() {
        carrinho.getProdutos().clear();
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList(
        "SELECT nome, preco, tipo FROM produto_loja ORDER BY id"
        );
        for (Map<String, Object> linha : linhas) {
            String nome = (String) linha.get("nome");
            double preco = ((Number) linha.get("preco")).doubleValue();
            TipoProduto tipo = TipoProduto.valueOf((String) linha.get("tipo"));
            carrinho.inserir(new Produto(nome, preco, tipo));
        }
    }

    @GetMapping("/")
    public String index(Model model) {
        carregarProdutosDoBanco();
       List<Map<String, Object>> interacoes = jdbcTemplate.queryForList(
        "SELECT nome_torcedor, mensagem FROM interacao_torcedor ORDER BY id DESC"
);
        model.addAttribute("produtos", carrinho.getProdutos());
        model.addAttribute("totalCarrinho", carrinho.calcularTotal());
        model.addAttribute("totaisPorTipo", carrinho.calcularTotalPorTipo());
        model.addAttribute("interacoes", interacoes);
        model.addAttribute("tiposProduto", TipoProduto.values());
        return "index";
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
    public String interagir(@RequestParam String nomeTorcedor, @RequestParam String mensagem) {
        if (nomeTorcedor != null && !nomeTorcedor.isBlank() && mensagem != null && !mensagem.isBlank()) {
            jdbcTemplate.update(
                    "INSERT INTO interacao_torcedor (nome_torcedor, mensagem) VALUES (?, ?)",
                    nomeTorcedor.trim(),
                    mensagem.trim()
            );
        }
        return "redirect:/";
    }

    @PostMapping("/ecommerce/adicionar")
    public String adicionarProduto(@RequestParam String nome,
                                   @RequestParam double preco,
                                   @RequestParam TipoProduto tipo) {
        Produto novo = new Produto(nome, preco, tipo);
        if (novo.produtoValido()) {
            jdbcTemplate.update(
                    "INSERT INTO produto_loja (nome, preco, tipo) VALUES (?, ?, ?)",
                    novo.getNome(),
                    novo.getPreco(),
                    novo.getTipo().name()
            );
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