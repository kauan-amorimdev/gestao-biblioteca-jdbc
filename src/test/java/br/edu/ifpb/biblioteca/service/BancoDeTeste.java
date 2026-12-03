package br.edu.ifpb.biblioteca.service;

import br.edu.ifpb.biblioteca.dao.ConnectionFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/** Cria um banco H2 em memória, com o mesmo schema do PostgreSQL, para cada teste. */
final class BancoDeTeste {

    private BancoDeTeste() {
    }

    static ConnectionFactory criar() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        ConnectionFactory factory = new ConnectionFactory(url, "sa", "");

        try (Connection conn = factory.getConnection();
             Statement st = conn.createStatement();
             InputStream in = BancoDeTeste.class.getResourceAsStream("/db/01_schema.sql")) {
            String schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String comando : schema.split(";")) {
                if (!comando.isBlank()) {
                    st.execute(comando);
                }
            }
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Falha ao preparar banco de teste", e);
        }
        return factory;
    }
}
