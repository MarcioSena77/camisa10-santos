package com.camisa10.santos.admin.model;

import java.time.LocalDateTime;

public record SocioAssinatura(
        Long id,
        Long usuarioId,
        String nomeSolicitante,
        String emailSolicitante,
        String cpf,
        String plano,
        StatusAssinatura status,
        String observacao,
        LocalDateTime solicitadoEm,
        LocalDateTime avaliadoEm,
        String avaliadoPor
) {
    public boolean isPendente() {
        return status == StatusAssinatura.PENDENTE;
    }
}
