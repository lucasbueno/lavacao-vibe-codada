package br.com.lavacao;

import br.com.lavacao.controller.ClienteController;
import br.com.lavacao.model.ClienteRepository;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class LavacaoApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ClienteRepository repository = new ClienteRepository(Path.of("lavacao.db"));
        try {
            repository.inicializar();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro ao iniciar");
            alert.setHeaderText("Não foi possível abrir o banco de dados.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(LavacaoApplication.class.getResource("/br/com/lavacao/view/cliente.fxml"));
        loader.setControllerFactory(type -> {
            if (type == ClienteController.class) {
                return new ClienteController(repository);
            }
            throw new IllegalArgumentException("Controlador desconhecido: " + type.getName());
        });
        stage.setTitle("Lavação - Clientes");
        stage.setScene(new Scene(loader.load()));
        stage.setMinWidth(400);
        stage.setMinHeight(360);
        stage.show();
        ((ClienteController) loader.getController()).carregarClientes();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
