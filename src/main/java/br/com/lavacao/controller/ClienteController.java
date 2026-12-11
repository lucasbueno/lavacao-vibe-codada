package br.com.lavacao.controller;

import br.com.lavacao.model.Cliente;
import br.com.lavacao.model.ClienteRepository;
import java.sql.SQLException;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {
    private final ClienteRepository repository;
    private Long clienteEmEdicao;

    @FXML private TextField nomeField;
    @FXML private TextField telefoneField;
    @FXML private TextField emailField;
    @FXML private ScrollPane telaScroll;
    @FXML private Label formularioTitulo;
    @FXML private Button salvarButton;
    @FXML private Button editarButton;
    @FXML private Button excluirButton;
    @FXML private TableView<Cliente> clientesTable;
    @FXML private TableColumn<Cliente, String> nomeColumn;
    @FXML private TableColumn<Cliente, String> telefoneColumn;
    @FXML private TableColumn<Cliente, String> emailColumn;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        nomeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().nome()));
        telefoneColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().telefone()));
        emailColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().email()));
        clientesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        editarButton.disableProperty().bind(clientesTable.getSelectionModel().selectedItemProperty().isNull());
        excluirButton.disableProperty().bind(clientesTable.getSelectionModel().selectedItemProperty().isNull());
    }

    @FXML
    public void carregarClientes() {
        try {
            clientesTable.getItems().setAll(repository.listar());
            clientesTable.setPlaceholder(new Label("Nenhum cliente para exibir."));
        } catch (SQLException e) {
            clientesTable.getItems().clear();
            clientesTable.setPlaceholder(new Label("Não foi possível carregar a lista."));
            mostrarMensagem(Alert.AlertType.ERROR, "Erro ao listar clientes",
                    "Não foi possível carregar a lista. Use Atualizar lista para tentar novamente.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void salvar() {
        Cliente cliente;
        try {
            cliente = new Cliente(nomeField.getText(), telefoneField.getText(), emailField.getText());
        } catch (IllegalArgumentException e) {
            mostrarMensagem(Alert.AlertType.WARNING, "Dados inválidos", e.getMessage());
            nomeField.requestFocus();
            return;
        }

        boolean editando = clienteEmEdicao != null;
        try {
            if (editando) {
                if (!repository.atualizar(clienteEmEdicao, cliente)) {
                    mostrarMensagem(Alert.AlertType.WARNING, "Cliente não encontrado",
                            "O cliente não existe mais. Seus dados foram mantidos na tela.");
                    carregarClientes();
                    return;
                }
            } else {
                repository.salvar(cliente);
            }
        } catch (SQLException e) {
            mostrarMensagem(Alert.AlertType.ERROR, "Erro ao salvar cliente",
                    "Não foi possível salvar o cliente. Seus dados foram mantidos na tela.\n\n" + e.getMessage());
            return;
        }

        limparFormulario();
        mostrarMensagem(Alert.AlertType.INFORMATION, "Cadastro realizado",
                editando ? "Cliente atualizado com sucesso." : "Cliente cadastrado com sucesso.");
        carregarClientes();
    }

    @FXML
    private void editar() {
        Cliente cliente = clientesTable.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            return;
        }
        if (cliente.id().equals(clienteEmEdicao)) {
            telaScroll.setVvalue(0);
            nomeField.requestFocus();
            return;
        }
        if (!nomeField.getText().isBlank() || !telefoneField.getText().isBlank() || !emailField.getText().isBlank()) {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Editar cliente");
            confirmacao.setHeaderText("Substituir os dados do formulário?");
            confirmacao.setContentText("Os dados não salvos serão perdidos.");
            confirmacao.initOwner(nomeField.getScene().getWindow());
            if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
        }
        clienteEmEdicao = cliente.id();
        nomeField.setText(cliente.nome());
        telefoneField.setText(cliente.telefone());
        emailField.setText(cliente.email());
        formularioTitulo.setText("Editar cliente");
        salvarButton.setText("Salvar alterações");
        telaScroll.setVvalue(0);
        nomeField.requestFocus();
    }

    @FXML
    private void excluir() {
        Cliente cliente = clientesTable.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Excluir cliente");
        confirmacao.setHeaderText("Excluir o cliente selecionado?");
        confirmacao.setContentText(cliente.nome() + (cliente.id().equals(clienteEmEdicao)
                ? "\nOs dados não salvos deste cliente no formulário serão descartados." : ""));
        confirmacao.initOwner(nomeField.getScene().getWindow());
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (!repository.excluir(cliente.id())) {
                mostrarMensagem(Alert.AlertType.WARNING, "Cliente não encontrado",
                        "O cliente não existe mais.");
                carregarClientes();
                return;
            }
        } catch (SQLException e) {
            mostrarMensagem(Alert.AlertType.ERROR, "Erro ao excluir cliente",
                    "Não foi possível excluir o cliente.\n\n" + e.getMessage());
            return;
        }

        if (cliente.id().equals(clienteEmEdicao)) {
            limparFormulario();
        }
        mostrarMensagem(Alert.AlertType.INFORMATION, "Cliente excluído", "Cliente excluído com sucesso.");
        carregarClientes();
    }

    @FXML
    private void limparFormulario() {
        clienteEmEdicao = null;
        nomeField.clear();
        telefoneField.clear();
        emailField.clear();
        formularioTitulo.setText("Novo cliente");
        salvarButton.setText("Salvar cliente");
        nomeField.requestFocus();
    }

    private void mostrarMensagem(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.initOwner(nomeField.getScene().getWindow());
        alert.showAndWait();
    }
}
