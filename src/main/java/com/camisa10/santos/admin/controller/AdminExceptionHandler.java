package com.camisa10.santos.admin.controller;

import com.camisa10.santos.admin.model.OperacaoAdminException;
import com.camisa10.santos.admin.security.AdminGuard;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(basePackages = "com.camisa10.santos.admin.controller")
public class AdminExceptionHandler {

    private final AdminGuard adminGuard;

    public AdminExceptionHandler(AdminGuard adminGuard) {
        this.adminGuard = adminGuard;
    }

    @ExceptionHandler(OperacaoAdminException.class)
    public Object tratarOperacaoAdmin(OperacaoAdminException ex,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        if (adminGuard.isRequisicaoHtml(request)) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/admin";
        }
        return ResponseEntity.status(ex.getStatus())
                .body(Map.of("erro", ex.getMessage()));
    }
}
