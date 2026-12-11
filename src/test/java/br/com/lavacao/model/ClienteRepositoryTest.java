package br.com.lavacao.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClienteRepositoryTest {
    @TempDir Path diretorio;

    @Test
    void salvaClientesDeFormaPersistente() throws SQLException {
        Path banco = diretorio.resolve("clientes.db");
        ClienteRepository repository = new ClienteRepository(banco);
        repository.inicializar();
        repository.salvar(new Cliente("  João D'Ávila  ", "  123  ", " joao@example.com "));
        repository.salvar(new Cliente("Maria", "", ""));

        new ClienteRepository(banco).inicializar();
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + banco);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT nome, telefone, email FROM clientes ORDER BY id")) {
            assertTrue(result.next());
            assertEquals("João D'Ávila", result.getString("nome"));
            assertEquals("123", result.getString("telefone"));
            assertEquals("joao@example.com", result.getString("email"));
            assertTrue(result.next());
            assertEquals("Maria", result.getString("nome"));
            assertEquals("", result.getString("telefone"));
            assertEquals("", result.getString("email"));
            assertFalse(result.next());
        }
    }

    @Test
    void rejeitaNomeVazio() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente("  ", "", ""));
        assertThrows(IllegalArgumentException.class, () -> new Cliente(null, "", ""));
    }

    @Test
    void informaFalhaDeAcessoAoBanco() {
        ClienteRepository repository = new ClienteRepository(diretorio.resolve("inexistente/clientes.db"));
        assertThrows(SQLException.class, repository::inicializar);
    }

    @Test
    void listaAtualizaEExcluiSomenteOClienteSelecionado() throws SQLException {
        Path banco = diretorio.resolve("clientes.db");
        ClienteRepository repository = new ClienteRepository(banco);
        repository.inicializar();
        repository.salvar(new Cliente("Zélia", "111", ""));
        repository.salvar(new Cliente("Ana", "222", "ana@example.com"));

        List<Cliente> clientes = new ClienteRepository(banco).listar();
        assertEquals(2, clientes.size());
        assertEquals("Ana", clientes.get(0).nome());
        Cliente ana = clientes.get(0);
        Cliente zelia = clientes.get(1);
        assertTrue(repository.atualizar(ana.id(), new Cliente("Ana Maria", "333", "novo@example.com")));
        assertEquals(new Cliente(ana.id(), "Ana Maria", "333", "novo@example.com"), repository.listar().get(0));
        assertTrue(repository.excluir(zelia.id()));
        assertEquals(List.of(new Cliente(ana.id(), "Ana Maria", "333", "novo@example.com")),
                new ClienteRepository(banco).listar());
        assertFalse(repository.atualizar(zelia.id(), new Cliente("Outro", "", "")));
        assertFalse(repository.excluir(zelia.id()));
        assertEquals(1, repository.listar().size());
    }

    @Test
    void informaFalhasNasOperacoesDeConsultaEAlteracao() {
        ClienteRepository repository = new ClienteRepository(diretorio.resolve("inexistente/clientes.db"));
        assertThrows(SQLException.class, repository::listar);
        assertThrows(SQLException.class, () -> repository.atualizar(1, new Cliente("Ana", "", "")));
        assertThrows(SQLException.class, () -> repository.excluir(1));
    }
}
