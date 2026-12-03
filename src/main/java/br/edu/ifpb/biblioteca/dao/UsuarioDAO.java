package br.edu.ifpb.biblioteca.dao;

import br.edu.ifpb.biblioteca.exception.DadosException;
import br.edu.ifpb.biblioteca.model.TipoUsuario;
import br.edu.ifpb.biblioteca.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO {

    private final Connection conn;

    public UsuarioDAO(Connection conn) {
        this.conn = conn;
    }

    public Usuario inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, matricula, email, tipo) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getMatricula());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getTipo().name());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getLong(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new DadosException("Erro ao cadastrar usuário", e);
        }
    }

    public Optional<Usuario> buscarPorId(long id) {
        return buscarUm("SELECT * FROM usuarios WHERE id = ?", id);
    }

    public Optional<Usuario> buscarPorMatricula(String matricula) {
        return buscarUm("SELECT * FROM usuarios WHERE matricula = ?", matricula);
    }

    public List<Usuario> listar() {
        String sql = "SELECT * FROM usuarios ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar usuários", e);
        }
    }

    private Optional<Usuario> buscarUm(String sql, Object parametro) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao buscar usuário", e);
        }
    }

    static Usuario mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "");
    }

    /** O prefixo permite reaproveitar o mapeamento em consultas com JOIN. */
    static Usuario mapear(ResultSet rs, String prefixo) throws SQLException {
        return Usuario.criar(
                TipoUsuario.valueOf(rs.getString(prefixo + "tipo")),
                rs.getLong(prefixo + "id"),
                rs.getString(prefixo + "nome"),
                rs.getString(prefixo + "matricula"),
                rs.getString(prefixo + "email"));
    }
}
