package br.edu.ifpb.biblioteca.dao;

import br.edu.ifpb.biblioteca.exception.DadosException;
import br.edu.ifpb.biblioteca.model.Emprestimo;
import br.edu.ifpb.biblioteca.model.LivroRanking;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmprestimoDAO {

    private static final String SELECT_COMPLETO = """
            SELECT e.*,
                   u.id AS u_id, u.nome AS u_nome, u.matricula AS u_matricula,
                   u.email AS u_email, u.tipo AS u_tipo,
                   l.id AS l_id, l.titulo AS l_titulo, l.autor AS l_autor, l.isbn AS l_isbn,
                   l.ano_publicacao AS l_ano_publicacao, l.quantidade_total AS l_quantidade_total,
                   l.quantidade_disponivel AS l_quantidade_disponivel
            FROM emprestimos e
            JOIN usuarios u ON u.id = e.usuario_id
            JOIN livros l ON l.id = e.livro_id
            """;

    private final Connection conn;

    public EmprestimoDAO(Connection conn) {
        this.conn = conn;
    }

    public Emprestimo inserir(Emprestimo emprestimo) {
        String sql = """
                INSERT INTO emprestimos (usuario_id, livro_id, data_emprestimo, data_prevista)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, emprestimo.getUsuario().getId());
            ps.setLong(2, emprestimo.getLivro().getId());
            ps.setDate(3, Date.valueOf(emprestimo.getDataEmprestimo()));
            ps.setDate(4, Date.valueOf(emprestimo.getDataPrevista()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    emprestimo.setId(rs.getLong(1));
                }
            }
            return emprestimo;
        } catch (SQLException e) {
            throw new DadosException("Erro ao registrar empréstimo", e);
        }
    }

    public Optional<Emprestimo> buscarPorId(long id) {
        List<Emprestimo> resultado = consultar(SELECT_COMPLETO + " WHERE e.id = ?", id);
        return resultado.stream().findFirst();
    }

    public List<Emprestimo> listarAtivos() {
        return consultar(SELECT_COMPLETO + " WHERE e.data_devolucao IS NULL ORDER BY e.data_prevista");
    }

    public List<Emprestimo> listarAtrasados(LocalDate hoje) {
        return consultar(SELECT_COMPLETO
                + " WHERE e.data_devolucao IS NULL AND e.data_prevista < ? ORDER BY e.data_prevista",
                Date.valueOf(hoje));
    }

    public int contarAtivosPorUsuario(long usuarioId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE usuario_id = ? AND data_devolucao IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao contar empréstimos", e);
        }
    }

    public boolean possuiAtraso(long usuarioId, LocalDate hoje) {
        String sql = """
                SELECT 1 FROM emprestimos
                WHERE usuario_id = ? AND data_devolucao IS NULL AND data_prevista < ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setDate(2, Date.valueOf(hoje));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DadosException("Erro ao verificar atrasos", e);
        }
    }

    public void registrarDevolucao(long emprestimoId, LocalDate dataDevolucao, BigDecimal multa) {
        String sql = "UPDATE emprestimos SET data_devolucao = ?, multa = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataDevolucao));
            ps.setBigDecimal(2, multa);
            ps.setLong(3, emprestimoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DadosException("Erro ao registrar devolução", e);
        }
    }

    /** Livros mais emprestados, usado no relatório da biblioteca. */
    public List<LivroRanking> rankingMaisEmprestados(int limite) {
        String sql = """
                SELECT l.titulo, l.autor, COUNT(e.id) AS total
                FROM livros l
                JOIN emprestimos e ON e.livro_id = l.id
                GROUP BY l.id, l.titulo, l.autor
                ORDER BY total DESC, l.titulo
                LIMIT ?
                """;
        List<LivroRanking> ranking = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ranking.add(new LivroRanking(rs.getString("titulo"), rs.getString("autor"), rs.getInt("total")));
                }
            }
            return ranking;
        } catch (SQLException e) {
            throw new DadosException("Erro ao gerar ranking", e);
        }
    }

    private List<Emprestimo> consultar(String sql, Object... parametros) {
        List<Emprestimo> emprestimos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    emprestimos.add(mapear(rs));
                }
            }
            return emprestimos;
        } catch (SQLException e) {
            throw new DadosException("Erro ao consultar empréstimos", e);
        }
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        Date devolucao = rs.getDate("data_devolucao");
        return new Emprestimo(
                rs.getLong("id"),
                UsuarioDAO.mapear(rs, "u_"),
                LivroDAO.mapear(rs, "l_"),
                rs.getDate("data_emprestimo").toLocalDate(),
                rs.getDate("data_prevista").toLocalDate(),
                devolucao == null ? null : devolucao.toLocalDate(),
                rs.getBigDecimal("multa"));
    }
}
