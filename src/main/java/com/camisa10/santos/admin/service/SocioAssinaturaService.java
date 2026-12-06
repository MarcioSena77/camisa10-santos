package com.camisa10.santos.admin.service;

import com.camisa10.santos.admin.model.OperacaoAdminException;
import com.camisa10.santos.admin.model.ResumoAssinaturasDTO;
import com.camisa10.santos.admin.model.SocioAssinatura;
import com.camisa10.santos.admin.model.StatusAssinatura;
import com.camisa10.santos.admin.repository.SocioAssinaturaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SocioAssinaturaService {

    private final SocioAssinaturaRepository socioAssinaturaRepository;

    public SocioAssinaturaService(SocioAssinaturaRepository socioAssinaturaRepository) {
        this.socioAssinaturaRepository = socioAssinaturaRepository;
    }

    public List<SocioAssinatura> listarPendentes() {
        return socioAssinaturaRepository.listarPorStatus(StatusAssinatura.PENDENTE);
    }

    public List<SocioAssinatura> listarTodas() {
        return socioAssinaturaRepository.listarTodas();
    }

    public List<SocioAssinatura> listarPorStatus(StatusAssinatura status) {
        if (status == null) {
            return listarTodas();
        }
        return socioAssinaturaRepository.listarPorStatus(status);
    }

    public SocioAssinatura buscarPorId(Long id) {
        validarId(id);
        return socioAssinaturaRepository.buscarPorId(id)
                .orElseThrow(() -> OperacaoAdminException.naoEncontrado(
                        "Assinatura de sócio-torcedor #" + id + " não encontrada."
                ));
    }

    public ResumoAssinaturasDTO obterResumo() {
        long pendentes = socioAssinaturaRepository.contarPorStatus(StatusAssinatura.PENDENTE);
        long aprovadas = socioAssinaturaRepository.contarPorStatus(StatusAssinatura.APROVADA);
        long recusadas = socioAssinaturaRepository.contarPorStatus(StatusAssinatura.RECUSADA);
        return new ResumoAssinaturasDTO(pendentes, aprovadas, recusadas, pendentes + aprovadas + recusadas);
    }

    public SocioAssinatura autorizar(Long id, String observacao, String avaliadoPor) {
        return transicionarStatus(
                id,
                StatusAssinatura.APROVADA,
                observacao,
                "Inscrição autorizada pelo administrador.",
                avaliadoPor
        );
    }

    public SocioAssinatura recusar(Long id, String observacao, String avaliadoPor) {
        return transicionarStatus(
                id,
                StatusAssinatura.RECUSADA,
                observacao,
                "Inscrição não autorizada pelo administrador.",
                avaliadoPor
        );
    }

    private SocioAssinatura transicionarStatus(Long id,
                                               StatusAssinatura destino,
                                               String observacaoInformada,
                                               String observacaoPadrao,
                                               String avaliadoPor) {
        SocioAssinatura atual = buscarPorId(id);
        if (!atual.status().podeTransicionarPara(destino)) {
            throw OperacaoAdminException.conflito(
                    "Transição inválida para a assinatura #" + id
                            + ": não é possível alterar de " + atual.status().getDescricao()
                            + " para " + destino.getDescricao() + "."
            );
        }

        String obsLimpa = (observacaoInformada != null && !observacaoInformada.isBlank())
                ? observacaoInformada.trim()
                : observacaoPadrao;
        if (obsLimpa.length() > 255) {
            throw OperacaoAdminException.validacao("A observação deve ter no máximo 255 caracteres.");
        }

        String responsavel = (avaliadoPor != null && !avaliadoPor.isBlank())
                ? avaliadoPor.trim()
                : "admin";

        return socioAssinaturaRepository.atualizarStatus(id, destino, obsLimpa, responsavel)
                .orElseThrow(() -> OperacaoAdminException.naoEncontrado(
                        "Assinatura de sócio-torcedor #" + id + " não encontrada."
                ));
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw OperacaoAdminException.validacao("Identificador de assinatura inválido.");
        }
    }
}
