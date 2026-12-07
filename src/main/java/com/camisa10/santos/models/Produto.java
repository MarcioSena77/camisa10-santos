package com.camisa10.santos.models;

import java.math.BigDecimal;
import java.util.Map;

// POJO - Plain Old Java Object
public class Produto {

    public static final int ESTOQUE_BAIXO = 20;

    private int id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private int estoque;
    private String imagem;       // nome do arquivo em uploads, caminho (/images/x.jpg) ou URL
    private String imagemVerso;  // opcional

    public Produto() {}

    // Construtor para INSERT (sem id)
    public Produto(String nome, String descricao, BigDecimal preco, int estoque, String imagem, String imagemVerso) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
        this.imagem = imagem;
        this.imagemVerso = imagemVerso;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }
    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }
    public String getImagemVerso() { return imagemVerso; }
    public void setImagemVerso(String imagemVerso) { this.imagemVerso = imagemVerso; }

    // Regras de estoque mostradas ao usuario
    public boolean isDisponivel() { return estoque > 0; }
    public boolean isEstoqueBaixo() { return estoque > 0 && estoque < ESTOQUE_BAIXO; }

    public String getImagemUrl() { return montarUrl(imagem); }
    public String getImagemVersoUrl() { return montarUrl(imagemVerso); }

    private String montarUrl(String valor) {
        if (valor == null || valor.isBlank()) {
            return "/images/escudo.jpg";
        }
        if (valor.startsWith("http://") || valor.startsWith("https://") || valor.startsWith("/")) {
            return valor;
        }
        return "/uploads/" + valor;
    }

    public static Produto converterRegistros(Map<String, Object> registro) {
        Produto p = new Produto();
        p.setId((Integer) registro.get("id"));
        p.setNome((String) registro.get("nome"));
        p.setDescricao((String) registro.get("descricao"));
        p.setPreco((BigDecimal) registro.get("preco"));
        p.setEstoque((Integer) registro.get("estoque"));
        p.setImagem((String) registro.get("imagem"));
        p.setImagemVerso((String) registro.get("imagem_verso"));
        return p;
    }
}
