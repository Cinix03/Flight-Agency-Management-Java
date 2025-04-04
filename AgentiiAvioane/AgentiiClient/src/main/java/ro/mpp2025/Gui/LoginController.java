package ro.mpp2025.Gui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Services.IAgentiiService;

import java.io.IOException;

public class LoginController {
    private IAgentiiService server;
    private HomeController homeController;
    private Angajat angajat;

    private static final Logger logger = LogManager.getLogger(LoginController.class);

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private CheckBox rememberMeCheckBox;
    @FXML
    private Button loginButton;
    @FXML
    private Button registerButton;
    @FXML
    private Text errorMessage;
    @FXML
    private Hyperlink forgotPasswordLink;

    private Parent homeParent;

    public LoginController() {
        angajat = new Angajat();
    }

    public void setServer(IAgentiiService server) {
        this.server = server;
    }

    public void setHomeParent(Parent parent) {
        this.homeParent = parent;
    }

    public void setHomeController(HomeController controller) {
        this.homeController = controller;
    }

    public void initialize() {
        // Inițializare componente, dacă este necesar
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            angajat.setUsername(username);
            angajat.setPassword(password);
            server.login(angajat, homeController);

            Stage stage = new Stage();
            stage.setTitle("Pagina Principală - " + angajat.getUsername());
            stage.setScene(new Scene(homeParent));
            stage.setOnCloseRequest(new EventHandler<>() {
                @Override
                public void handle(WindowEvent event) {
                    homeController.logout();
                    logger.debug("Închidere aplicație");
                    System.exit(0);
                }
            });

            stage.show();
            homeController.setAngajat(angajat);
            // Aici poți adăuga orice alte setări necesare pentru homeController

            ((Node)(event.getSource())).getScene().getWindow().hide();

        } catch (Exception e) {
            errorMessage.setText("Parola/Username greșită");
            logger.error("Eroare la autentificare: {}", e.getMessage());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aplicație MPP");
            alert.setHeaderText("Autentificare eșuată");
            alert.setContentText("Username sau parolă incorectă");
            alert.showAndWait();
        }
    }

    @FXML
    public void handleRegister(ActionEvent event) {

    }

    @FXML
    public void handleForgotPassword(ActionEvent event) {
        // Implementează logica pentru recuperarea parolei
    }

    @FXML
    public void handleCancel(ActionEvent event) {
        System.exit(0);
    }
}