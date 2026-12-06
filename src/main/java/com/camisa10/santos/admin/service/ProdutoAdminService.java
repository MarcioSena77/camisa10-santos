package com.camisa10.santos.admin.service;

import com.camisa10.santos.admin.model.OperacaoAdminException;
import com.camisa10.santos.admin.model.ProdutoAdmin;
import com.camisa10.santos.admin.model.ProdutoRequest;
import com.camisa10.santos.admin.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProdutoAdminService {

    private final ProdutoRepository produtoRepository;

    public ProdutoAdminService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public List<ProdutoAdmin> listarTodos() {
        return produtoRepository.listarTodos();
    }

    public List<ProdutoAdmin> listarDisponiveis() {
        return produtoRepository.listarDisponiveis();
    }

    public ProdutoAdmin buscarPorId(Long id) {
        validarId(id);
        return produtoRepository.buscarPorId(id)
                .orElseThrow(() -> OperacaoAdminException.naoEncontrado("Produto #" + id + " não encontrado."));
    }

    public ProdutoAdmin cadastrar(ProdutoRequest request) {
        ProdutoRequest validado = validarENormalizar(request);
        return produtoRepository.inserir(validado);
    }

    public ProdutoAdmin atualizar(Long id, ProdutoRequest request) {
        validarId(id);
        ProdutoRequest validado = validarENormalizar(request);
        return produtoRepository.atualizar(id, validado)
                .orElseThrow(() -> OperacaoAdminException.naoEncontrado("Produto #" + id + " não encontrado."));
    }

    public void excluir(Long id) {
        validarId(id);
        boolean removido = produtoRepository.excluir(id);
        if (!removido) {
            throw OperacaoAdminException.naoEncontrado("Produto #" + id + " não encontrado.");
        }
    }

    public long contarTodos() {
        return produtoRepository.contarTodos();
    }

    public long contarDisponiveis() {
        return produtoRepository.contarDisponiveis();
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw OperacaoAdminException.validacao("Identificador de produto inválido.");
        }
    }

    private ProdutoRequest validarENormalizar(ProdutoRequest request) {
        if (request == null) {
            throw OperacaoAdminException.validacao("Dados do produto são obrigatórios.");
        }
        ProdutoRequest normalizado = request.normalizado();
        if (normalizado.nome().isBlank()) {
            throw OperacaoAdminException.validacao("Informe o nome do produto.");
        }
        if (normalizado.nome().length() > 100) {
            throw OperacaoAdminException.validacao("O nome do produto deve ter no máximo 100 caracteres.");
        }
        if (normalizado.descricao().length() > 255) {
            throw OperacaoAdminException.validacao("A descrição do produto deve ter no máximo 255 caracteres.");
        }
        if (normalizado.preco() == null || normalizado.preco().compareTo(BigDecimal.ZERO) <= 0) {
            throw OperacaoAdminException.validacao("O preço do produto deve ser maior que zero.");
        }
        if (normalizado.tipo() == null) {
            throw OperacaoAdminException.validacao("Selecione a categoria/tipo do produto.");
        }
        if (normalizado.estoque() < 0) {
            throw OperacaoAdminException.validacao("O estoque não pode ser negativo.");
        }
        BigDecimal precoAjustado = normalizado.preco().setScale(2, RoundingMode.HALF_UP);
        return new ProdutoRequest(
                normalizado.nome(),
                normalizado.descricao(),
                precoAjustado,
                normalizado.tipo(),
                normalizado.estoque(),
                normalizado.disponivel()
        );
    }
}
