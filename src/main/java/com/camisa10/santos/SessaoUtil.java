package com.camisa10.santos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class SessaoUtil {

    public static final String CHAVE_USUARIO_LOGADO = "usuarioLogado";
    public static final String CHAVE_CARRINHO = "carrinhoSessao";
    public static final String CHAVE_DESTINO_POS_LOGIN = "destinoPosLogin";

    private SessaoUtil() {
    }

    public static Usuario obterUsuarioLogado(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(CHAVE_USUARIO_LOGADO);
        if (attr instanceof Usuario usuario) {
            return usuario;
        }
        return null;
    }

    public static Usuario obterUsuarioLogado(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return obterUsuarioLogado(request.getSession(false));
    }

    public static void salvarUsuarioLogado(HttpSession session, Usuario usuario) {
        session.setAttribute(CHAVE_USUARIO_LOGADO, usuario.semSenha());
    }

    public static CarrinhoSessao obterCarrinhoSemCriar(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return obterCarrinhoSemCriar(request.getSession(false));
    }

    public static CarrinhoSessao obterCarrinhoSemCriar(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(CHAVE_CARRINHO);
        if (attr instanceof CarrinhoSessao carrinho) {
            return carrinho;
        }
        return null;
    }

    public static CarrinhoSessao obterOuCriarCarrinho(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        CarrinhoSessao carrinho = obterCarrinhoSemCriar(session);
        if (carrinho == null) {
            carrinho = new CarrinhoSessao();
            session.setAttribute(CHAVE_CARRINHO, carrinho);
        }
        return carrinho;
    }

    public static void salvarCarrinho(HttpSession session, CarrinhoSessao carrinho) {
        if (session != null && carrinho != null) {
            session.setAttribute(CHAVE_CARRINHO, carrinho);
        }
    }

    public static void salvarDestinoPosLogin(HttpServletRequest request, String destino) {
        if (request != null && destino != null && !destino.isBlank()) {
            request.getSession(true).setAttribute(CHAVE_DESTINO_POS_LOGIN, destino);
        }
    }

    public static String consumirDestinoPosLogin(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(CHAVE_DESTINO_POS_LOGIN);
        session.removeAttribute(CHAVE_DESTINO_POS_LOGIN);
        return attr instanceof String destino ? destino : null;
    }

    public static void encerrarSessao(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    public static boolean isAdmin(HttpSession session) {
        Usuario usuario = obterUsuarioLogado(session);
        return usuario != null && usuario.isAdmin();
    }

    public static boolean isAutenticado(HttpSession session) {
        return obterUsuarioLogado(session) != null;
    }
}
