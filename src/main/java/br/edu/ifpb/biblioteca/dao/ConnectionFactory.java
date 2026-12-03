package br.edu.ifpb.biblioteca.dao;

import br.edu.ifpb.biblioteca.exception.DadosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private final String url;
    private final String usuario;
    private final String senha;

    public ConnectionFactory(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    /** Lê a configuração das variáveis de ambiente, com valores padrão para rodar local. */
    public static ConnectionFactory fromEnv() {
        return new ConnectionFactory(
                env("DB_URL", "jdbc:postgresql://localhost:5432/biblioteca"),
                env("DB_USER", "postgres"),
                env("DB_PASSWORD", "postgres"));
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new DadosException("Não foi possível conectar ao banco: " + e.getMessage(), e);
        }
    }
}
