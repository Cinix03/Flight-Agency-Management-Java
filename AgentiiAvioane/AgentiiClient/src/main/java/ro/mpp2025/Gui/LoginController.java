package ro.mpp2025.Gui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Agentie;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Services.Crypt;
import ro.mpp2025.Services.IAgentiiService;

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
    private TextField numeField;
    @FXML
    private TextField prenumeField;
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
        logger.debug("Constructor LoginController");
    }

    public void setServer(IAgentiiService s) {
        server = s;
        logger.debug("Server setat în LoginController");
    }

    public void setHomeParent(Parent p) {
        homeParent = p;
        logger.debug("Home parent setat în LoginController");
    }

    public void setHomeController(HomeController controller) {
        homeController = controller;
        logger.debug("HomeController setat în LoginController");
    }

    public void handleLogin(ActionEvent actionEvent) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        angajat = new Angajat();
        angajat.setUsername(username);
        angajat.setPassword(password);

        try {
            angajat = server.login(angajat, homeController);
            System.out.println(angajat.getId());
            logger.info("Autentificare reușită pentru " + angajat.getUsername());

            Stage stage = new Stage();
            stage.setTitle("Aplicație Agenție - " + angajat.getUsername());
            stage.setScene(new Scene(homeParent));
            stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                @Override
                public void handle(WindowEvent event) {
                    homeController.logout();
                    logger.debug("Închidere aplicație");
                    System.exit(0);
                }
            });

            stage.show();
            homeController.setAngajat(angajat);
            homeController.loadFlightData();
            homeController.setComboBoxes();
            ((Node)(actionEvent.getSource())).getScene().getWindow().hide();

        } catch (Exception e) {
            logger.error("Eroare autentificare: " + e.getMessage());
            errorMessage.setText("Parola/Username greșită");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aplicație Agenție");
            alert.setHeaderText("Autentificare eșuată");
            alert.setContentText("Username sau parolă incorectă");
            alert.showAndWait();
        }
    }

    public void handleCancel(ActionEvent actionEvent) {
        logger.debug("Aplicație închisă din LoginController");
        System.exit(0);
    }

    public void setAngajat(Angajat angajat) {
        this.angajat = angajat;
    }

    public void handleRegister(ActionEvent actionEvent) {
        String username = usernameField.getText();
        String passwordCrypted = Crypt.encrypt(passwordField.getText());
        String nume = numeField.getText();
        String prenume = prenumeField.getText();
        Agentie agentie = new Agentie();
        agentie.setId(1L);

        server.register(new Angajat(agentie, nume, prenume, username, passwordCrypted));

    }

    public void handleForgotPassword(ActionEvent actionEvent) {
        logger.info("Funcționalitate de recuperare parolă solicitată");
        // Implementare pentru recuperare parolă
    }
}