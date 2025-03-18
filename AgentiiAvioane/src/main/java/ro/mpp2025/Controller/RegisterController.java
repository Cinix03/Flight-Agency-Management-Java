package ro.mpp2025.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import ro.mpp2025.Domain.Agentie;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Service.AngajatService;
import ro.mpp2025.Service.TichetService;
import ro.mpp2025.Service.ZborService;
import ro.mpp2025.Utils.Crypt;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Objects;


public class RegisterController {
    private AngajatService angajatService;
    private ZborService zborService;
    private TichetService tichetService;
    private static final Logger logger = LogManager.getLogger(RegisterController.class.getName());

    @FXML
    public TextField firstNameField;
    @FXML
    public TextField lastNameField;
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public PasswordField confirmPasswordField;
    @FXML
    public CheckBox termsCheckBox;
    @FXML
    public CheckBox newsletterCheckBox;
    @FXML
    public Text errorMessage;
    @FXML
    public Button registerButton;
    @FXML
    public Button cancelButton;
    @FXML
    public Hyperlink loginLink;

    public RegisterController() {}

    public void initialize() {

    }

    public void setAngajatService(AngajatService angajatService) {
        this.angajatService = angajatService;
    }

    public void setZborService(ZborService zborService) {
        this.zborService = zborService;
    }

    public void setTichetService(TichetService tichetService) {this.tichetService = tichetService;}

    @FXML
    public void handleRegister() {
        try {
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String username = usernameField.getText();
            String password = Crypt.encrypt(passwordField.getText());
            String confirmPassword = Crypt.encrypt(confirmPasswordField.getText());
            if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || !Objects.equals(passwordField.getText(), confirmPasswordField.getText())) {
                errorMessage.setVisible(true);
                errorMessage.setText("Please fill all the required fields/Password problems");
            } else {
                Agentie a = new Agentie(1L, "Alin");
                angajatService.registerAngajat(new Angajat(a, lastName, firstName, username, password));
            }
        }catch (Exception e) {
            errorMessage.setVisible(true);
            errorMessage.setText("Please fill all the required fields/Password problems");
            logger.error("Eroare la register handleRegister: {}", e.getMessage());
        }
    }

    @FXML
    public void handleCancel() {

    }

    @FXML
    public void handleLoginRedirect() {
        logger.info("Navigare către pagina de Logare");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent registerRoot = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            Scene registerScene = new Scene(registerRoot);
            LoginController controller = loader.getController();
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
}
