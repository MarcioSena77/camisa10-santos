package com.camisa10.santos;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Usuario> USUARIO_COM_SENHA_MAPPER = (rs, rowNum) -> new Usuario(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("senha"),
            PerfilUsuario.valueOf(rs.getString("perfil"))
    );

    private static final RowMapper<Usuario> USUARIO_SEM_SENHA_MAPPER = (rs, rowNum) -> new Usuario(
            rs.getLong("id"),
            rs.getString("nome"),
            null,
            PerfilUsuario.valueOf(rs.getString("perfil"))
    );

    public UsuarioService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ResultadoAutenticacao(boolean sucesso, Usuario usuario, String mensagemErro) {
        public static ResultadoAutenticacao ok(Usuario usuario) {
            return new ResultadoAutenticacao(true, usuario.semSenha(), null);
        }

        public static ResultadoAutenticacao erro(String mensagemErro) {
            return new ResultadoAutenticacao(false, null, mensagemErro);
        }
    }

    public Optional<Usuario> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return Optional.empty();
        }
        List<Usuario> encontrados = jdbcTemplate.query(
                "SELECT id, nome, senha, perfil FROM usuario WHERE LOWER(nome) = LOWER(?)",
                USUARIO_COM_SENHA_MAPPER,
                nome.trim()
        );
        return encontrados.stream().findFirst();
    }

    public boolean nomeJaCadastrado(String nome) {
        if (nome == null || nome.isBlank()) {
            return false;
        }
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE LOWER(nome) = LOWER(?)",
                Integer.class,
                nome.trim()
        );
        return count != null && count > 0;
    }

    public void cadastrarTorcedor(String nome, String senhaPlana) {
        jdbcTemplate.update(
                "INSERT INTO usuario (nome, senha, perfil) VALUES (?, ?, ?)",
                nome.trim(),
                SenhaUtil.gerarHash(senhaPlana),
                PerfilUsuario.TORCEDOR.name()
        );
    }

    public ResultadoAutenticacao autenticar(String nomeUsuario, String senha) {
        if (nomeUsuario == null || nomeUsuario.isBlank() || senha == null || senha.isBlank()) {
            return ResultadoAutenticacao.erro("Informe o usuário e a senha para entrar.");
        }

        Optional<Usuario> usuarioOpt = buscarPorNome(nomeUsuario);
        if (usuarioOpt.isEmpty()) {
            return ResultadoAutenticacao.erro("Usuário ou senha inválidos.");
        }

        Usuario usuario = usuarioOpt.get();
        if (!SenhaUtil.verificar(senha, usuario.getSenha())) {
            return ResultadoAutenticacao.erro("Usuário ou senha inválidos.");
        }

        return ResultadoAutenticacao.ok(usuario);
    }

    public List<Usuario> listarTodos() {
        return jdbcTemplate.query(
                "SELECT id, nome, perfil FROM usuario ORDER BY id DESC",
                USUARIO_SEM_SENHA_MAPPER
        );
    }

    public void atualizarPerfil(Long id, PerfilUsuario novoPerfil) {
        jdbcTemplate.update(
                "UPDATE usuario SET perfil = ? WHERE id = ?",
                novoPerfil.name(),
                id
        );
    }

    public void excluirPorId(Long id) {
        jdbcTemplate.update("DELETE FROM usuario WHERE id = ?", id);
    }
}
