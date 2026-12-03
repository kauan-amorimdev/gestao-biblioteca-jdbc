package br.edu.ifpb.biblioteca.dao;

import br.edu.ifpb.biblioteca.exception.DadosException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

/**
 * Abre uma conexão, executa a ação e faz commit.
 * Se qualquer exceção acontecer no meio, faz rollback de tudo.
 */
public class Transacao {

    private final ConnectionFactory connectionFactory;

    public Transacao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public <T> T executar(Function<Connection, T> acao) {
        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T resultado = acao.apply(conn);
                conn.commit();
                return resultado;
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DadosException("Erro na transação com o banco", e);
        }
    }
}
