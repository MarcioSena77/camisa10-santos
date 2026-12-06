package com.camisa10.santos;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UsuarioSessaoAdvice {

    @ModelAttribute("usuarioLogado")
    public Usuario usuarioLogado(HttpServletRequest request) {
        return SessaoUtil.obterUsuarioLogado(request);
    }

    @ModelAttribute("quantidadeItensCarrinho")
    public int quantidadeItensCarrinho(HttpServletRequest request) {
        CarrinhoSessao carrinho = SessaoUtil.obterCarrinhoSemCriar(request);
        return carrinho != null ? carrinho.getQuantidadeTotalItens() : 0;
    }
}
