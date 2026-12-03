package br.edu.ifpb.biblioteca.dao;

import br.edu.ifpb.biblioteca.exception.DadosException;
import br.edu.ifpb.biblioteca.model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivroDAO {

    private final Connection conn;

    public LivroDAO(Connection conn) {
        this.conn = conn;
    }

    public Livro inserir(Livro livro) {
        String sql = """
                INSERT INTO livros (titulo, autor, isbn, ano_publicacao, quantidade_total, quantidade_disponivel)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getAutor());
            ps.setString(3, livro.getIsbn());
            if (livro.getAnoPublicacao() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, livro.getAnoPublicacao());
            }
            ps.setInt(5, livro.getQuantidadeTotal());
            ps.setInt(6, livro.getQuantidadeDisponivel());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    livro.setId(rs.getLong(1));
                }
            }
            return livro;
        } catch (SQLException e) {
            throw new DadosException("Erro ao cadastrar livro", e);
        }
    }

    public Optional<Livro> buscarPorId(long id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM livros WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao buscar livro", e);
        }
    }

    public List<Livro> listar() {
        return listar("SELECT * FROM livros ORDER BY titulo", null);
    }

    public List<Livro> buscarPorTitulo(String trecho) {
        return listar("SELECT * FROM livros WHERE LOWER(titulo) LIKE ? ORDER BY titulo",
                "%" + trecho.toLowerCase() + "%");
    }

    /**
     * Soma (ou subtrai) da quantidade disponível. A condição no WHERE impede
     * que o estoque fique negativo mesmo com dois empréstimos ao mesmo tempo.
     */
    public boolean alterarDisponibilidade(long livroId, int variacao) {
        String sql = """
                UPDATE livros SET quantidade_disponivel = quantidade_disponivel + ?
                WHERE id = ?
                  AND quantidade_disponivel + ? >= 0
                  AND quantidade_disponivel + ? <= quantidade_total
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variacao);
            ps.setLong(2, livroId);
            ps.setInt(3, variacao);
            ps.setInt(4, variacao);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DadosException("Erro ao atualizar estoque do livro", e);
        }
    }

    private List<Livro> listar(String sql, String parametro) {
        List<Livro> livros = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    livros.add(mapear(rs));
                }
            }
            return livros;
        } catch (SQLException e) {
            throw new DadosException("Erro ao listar livros", e);
        }
    }

    static Livro mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "");
    }

    static Livro mapear(ResultSet rs, String prefixo) throws SQLException {
        int ano = rs.getInt(prefixo + "ano_publicacao");
        Integer anoPublicacao = rs.wasNull() ? null : ano;
        return new Livro(
                rs.getLong(prefixo + "id"),
                rs.getString(prefixo + "titulo"),
                rs.getString(prefixo + "autor"),
                rs.getString(prefixo + "isbn"),
                anoPublicacao,
                rs.getInt(prefixo + "quantidade_total"),
                rs.getInt(prefixo + "quantidade_disponivel"));
    }
}
