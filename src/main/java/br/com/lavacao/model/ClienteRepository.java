package br.com.lavacao.model;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ClienteRepository {
    private final String url;

    public ClienteRepository(Path banco) {
        this.url = "jdbc:sqlite:" + Objects.requireNonNull(banco).toAbsolutePath();
    }

    public void inicializar() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS clientes (
                    id INTEGER PRIMARY KEY,
                    nome TEXT NOT NULL,
                    telefone TEXT NOT NULL,
                    email TEXT NOT NULL
                )
                """;
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void salvar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nome, telefone, email) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cliente.nome());
            statement.setString(2, cliente.telefone());
            statement.setString(3, cliente.email());
            statement.executeUpdate();
        }
    }

    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT id, nome, telefone, email FROM clientes ORDER BY nome COLLATE NOCASE, id";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                clientes.add(new Cliente(result.getLong("id"), result.getString("nome"),
                        result.getString("telefone"), result.getString("email")));
            }
        }
        return clientes;
    }

    public boolean atualizar(long id, Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nome = ?, telefone = ?, email = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cliente.nome());
            statement.setString(2, cliente.telefone());
            statement.setString(3, cliente.email());
            statement.setLong(4, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean excluir(long id) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("DELETE FROM clientes WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
