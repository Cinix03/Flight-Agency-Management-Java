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
import ro.mpp2025.Service.TichetService;
import ro.mpp2025.Service.ZborService;
import ro.mpp2025.Utils.Crypt;

import java.awt.event.ActionEvent;
import java.io.IOException;

public class LoginController {
    AngajatService angajatService;
    ZborService zborService;
    TichetService tichetService;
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

    public void setZborService(ZborService zborService) {
        this.zborService = zborService;
    }

    public void setTichetService(TichetService tichetService) {this.tichetService = tichetService;}

    public void initialize() {

    }

    @FXML
    public void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try{
            Angajat angajat = angajatService.getAngajatByUsername(username);
            if(angajat.getPassword()!=null && !Crypt.checkPassword(password, angajat.getPassword())){
                passwordField.clear();
                throw new RuntimeException("Parola gresita");
            }
            else{
                openMainWindow(angajat);
            }
        }catch (Exception e){
            errorMessage.setText("Parola/Username gresita");
            logger.error(e);
        }
    }

    private void openMainWindow(Angajat angajat) {
        logger.info("Navigare către Home");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
            Parent registerRoot = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            Scene registerScene = new Scene(registerRoot);
            HomeController controller = loader.getController();
            controller.setTichetService(tichetService);
            controller.setZborService(zborService);
            controller.setAngajat(angajat);
            stage.setTitle("Înregistrare utilizator nou");
            stage.setScene(registerScene);
            stage.show();

            logger.info("Pagina de înregistrare afișată cu succes");
        } catch (IOException e) {
            logger.error(e.getMessage());
            errorMessage.setText("Eroare la navigare. Vă rugăm încercați din nou.");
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
            controller.setZborService(zborService);
            controller.setTichetService(tichetService);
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
