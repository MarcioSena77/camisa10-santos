package com.camisa10.santos.admin.security;

import com.camisa10.santos.SessaoUtil;
import com.camisa10.santos.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAccessInterceptor implements HandlerInterceptor {

    private final AdminGuard adminGuard;

    public AdminAccessInterceptor(AdminGuard adminGuard) {
        this.adminGuard = adminGuard;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws IOException {
        Usuario logado = SessaoUtil.obterUsuarioLogado(request);

        if (logado == null) {
            if (adminGuard.isRequisicaoHtml(request)) {
                response.sendRedirect(request.getContextPath() + "/entrar?acessoRestrito=true");
            } else {
                escreverErroJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Autenticação obrigatória como Administrador.");
            }
            return false;
        }

        if (!logado.isAdmin()) {
            if (adminGuard.isRequisicaoHtml(request)) {
                response.sendRedirect(request.getContextPath() + "/torcedor?acessoNegado=admin");
            } else {
                escreverErroJson(response, HttpServletResponse.SC_FORBIDDEN,
                        "Acesso negado: perfil ADMIN obrigatório.");
            }
            return false;
        }

        return true;
    }

    private void escreverErroJson(HttpServletResponse response, int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"erro\":\"" + mensagem + "\"}");
    }
}
