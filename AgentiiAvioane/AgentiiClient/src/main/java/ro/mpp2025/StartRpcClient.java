package ro.mpp2025;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ro.mpp2025.Gui.HomeController;
import ro.mpp2025.Gui.LoginController;
import ro.mpp2025.Gui.MainController;
import ro.mpp2025.Services.IAgentiiService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URL;


public class StartRpcClient extends Application {
    private Stage primaryStage;
    private static int defaultPort = 55555;
    private static String defaultServer="localhost";

    private static Logger logger = LogManager.getLogger(StartRpcClient.class);

    public void start(Stage primaryStage) throws IOException {
        logger.debug("Starting RPC client");
        String serverIP = "127.0.0.1";
        int serverPort = defaultPort;
        logger.info("Starting RPC client");
        logger.info("Server IP: " + serverIP);
        logger.info("Server Port: " + serverPort);
        IAgentiiService server = new AgentiiServicesRpcProxy(serverIP, serverPort);

        URL location = getClass().getResource("/Login.fxml");
        System.out.println("FXML location = " + location);  // <- linie de debug


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Login.fxml"));
        Parent root = fxmlLoader.load();
        LoginController loginController = fxmlLoader.getController();
        loginController.setServer(server);
        FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("/Home.fxml"));
        Parent homeRoot = homeLoader.load();
        HomeController homeController = homeLoader.getController();
        homeController.setServer(server);

        loginController.setHomeController(homeController);
        loginController.setHomeParent(homeRoot);

        primaryStage.setTitle("Agentii Client");
        primaryStage.setScene(new Scene(root, 300, 130));
        primaryStage.show();

    }
}
