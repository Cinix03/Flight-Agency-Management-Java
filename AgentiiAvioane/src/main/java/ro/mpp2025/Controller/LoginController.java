package ro.mpp2025.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Main;
import ro.mpp2025.Service.AngajatService;

import java.awt.event.ActionEvent;
import java.io.IOException;

public class LoginController {
    AngajatService angajatService;
    private static final Logger logger = LogManager.getLogger(LoginController.class);
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public CheckBox rememberMeCheckBox;
    @FXML
    public Button loginButton;
    @FXML
    public Button registerButton;
    @FXML
    public Text errorMessage;
    @FXML
    public Hyperlink forgotPasswordLink;

    public LoginController() {

    }

    public void setAngajatService(AngajatService angajatService) {
        this.angajatService = angajatService;
    }

    public void initialize() {

    }

    @FXML
    public void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try{
            Angajat angajat = angajatService.getAngajatByUsername(username);
            if(angajat.getPassword()!=null && angajat.getPassword().equals(password)){
                throw new RuntimeException("Parola gresita");
            }
        }catch (Exception e){
            errorMessage.setText("Ceva a esuat");
            logger.error(e);
        }
    }

    @FXML
    public void handleRegister() {
        logger.info("Navigare către pagina de înregistrare");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Register.fxml"));
            Parent registerRoot = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            Scene registerScene = new Scene(registerRoot);
            RegisterController controller = loader.getController();
            controller.setAngajatService(angajatService);
            stage.setTitle("Înregistrare utilizator nou");
            stage.setScene(registerScene);
            stage.show();

            logger.info("Pagina de înregistrare afișată cu succes");
        } catch (IOException e) {
            logger.info(e.getMessage());
            errorMessage.setText("Eroare la navigare. Vă rugăm încercați din nou.");
        }
    }

    @FXML
    public void handleForgotPassword() {
    }

    private void openHomePage(){

    }
}
