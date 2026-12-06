package com.camisa10.santos.admin.security;

import com.camisa10.santos.SessaoUtil;
import com.camisa10.santos.Usuario;
import com.camisa10.santos.admin.model.OperacaoAdminException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AdminGuard {

    public Usuario exigirAdmin(HttpServletRequest request) {
        Usuario logado = SessaoUtil.obterUsuarioLogado(request);
        if (logado == null) {
            throw new OperacaoAdminException(
                    HttpStatus.UNAUTHORIZED,
                    "Autenticação obrigatória como Administrador."
            );
        }
        if (!logado.isAdmin()) {
            throw new OperacaoAdminException(
                    HttpStatus.FORBIDDEN,
                    "Acesso negado: esta operação é restrita ao perfil ADMIN."
            );
        }
        return logado;
    }

    public boolean isRequisicaoHtml(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String contentType = request.getContentType();
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return false;
        }
        if (contentType != null && contentType.contains("application/json")) {
            return false;
        }
        return accept != null && accept.contains("text/html");
    }
}
