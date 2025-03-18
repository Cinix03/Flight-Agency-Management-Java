package ro.mpp2025;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Controller.LoginController;
import ro.mpp2025.Repository.ActualRepos.AgentieDbRepository;
import ro.mpp2025.Repository.ActualRepos.AngajatDbRepository;
import ro.mpp2025.Repository.ActualRepos.TichetDbRepository;
import ro.mpp2025.Repository.ActualRepos.ZborDbRepository;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;
import ro.mpp2025.Service.AngajatService;
import ro.mpp2025.Service.TichetService;
import ro.mpp2025.Service.ZborService;

public class Main extends Application {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Start");
        launch(args); // Inițializează JavaFX
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Încărcare fișier FXML pentru login");
            AgentieDbRepository agentieDbRepository = new AgentieDbRepository();
            AngajatDbRepository angajatDbRepository = new AngajatDbRepository(agentieDbRepository);
            AngajatService angajatService = new AngajatService(angajatDbRepository);
            ZborDbRepository zborRepository = new ZborDbRepository();
            ZborService zborService = new ZborService(zborRepository);
            TichetDbRepository tichetDbRepository = new TichetDbRepository(angajatDbRepository, zborRepository);
            TichetService tichetService = new TichetService(tichetDbRepository);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setAngajatService(angajatService);
            controller.setZborService(zborService);
            controller.setTichetService(tichetService);

            Scene scene = new Scene(root, 600, 400);

            primaryStage.setTitle("Autentificare");
            primaryStage.setScene(scene);
            primaryStage.show();

            logger.info("Fereastra de login este acum vizibilă.");
        } catch (Exception e) {
            logger.error("Eroare la încărcarea interfeței: {}", e.getMessage(), e);
        }
    }
}