package ro.mpp2025.Gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Gui.HomeController;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiObserver;
import ro.mpp2025.Services.IAgentiiService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainController implements IAgentiiObserver {
    private static final Logger logger = LogManager.getLogger(MainController.class);
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private IAgentiiService server;
    private Angajat currentAngajat;
    private HomeController homeController;

    public MainController() {
        // Constructor
    }

    public void setServer(IAgentiiService server) {
        this.server = server;
    }

    public void setCurrentAngajat(Angajat angajat) {
        this.currentAngajat = angajat;
    }

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    // Metode pentru autentificare
    public boolean login(String username, String password) {
        try {
            Angajat angajat = new Angajat();
            angajat.setUsername(username);
            angajat.setPassword(password);
            server.login(angajat, this);
            this.currentAngajat = angajat;
            return true;
        } catch (Exception e) {
            logger.error("Eroare la autentificare: {}", e.getMessage());
            return false;
        }
    }

    public void logout() {
        try {
            server.logout(currentAngajat, this);
            logger.info("Deconectare reușită pentru utilizatorul: {}", currentAngajat.getUsername());
        } catch (Exception e) {
            logger.error("Eroare la deconectare: {}", e.getMessage());
        }
    }

    // Metode pentru manipularea zborurilor
    public ObservableList<Zbor> getAllAvailableFlights() {
        List<Zbor> zboruri = server.getZboruriAvailable();
        logger.info("Au fost încărcate {} zboruri disponibile", zboruri.size());
        return FXCollections.observableArrayList(zboruri);
    }

    public ObservableList<Zbor> searchFlights(String destinatie, LocalDate data) {
        if (data != null && destinatie != null) {
            List<Zbor> zboruri = server.getZboruriDataSiDestinatie(data, destinatie);
            logger.info("Au fost găsite {} zboruri pentru destinația {} și data {}",
                    zboruri.size(), destinatie, data);
            return FXCollections.observableArrayList(zboruri);
        } else {
            logger.info("Parametrii de căutare incompleți");
            return FXCollections.observableArrayList();
        }
    }

    public ObservableList<String> getAllDestinations() {
        return FXCollections.observableArrayList(server.getDestinatii());
    }

    // Metode pentru bilete
    public boolean purchaseTicket(Zbor zbor, int numarLocuri) {
        try {
            if (numarLocuri <= 0 || numarLocuri > zbor.getNumarLocuriDisponibile()) {
                logger.error("Număr invalid de locuri: {}", numarLocuri);
                return false;
            }

            Tichet tichetDeAdaugat = new Tichet(currentAngajat, zbor, numarLocuri);
            server.addTichet(tichetDeAdaugat);
            logger.info("Bilet achiziționat cu succes: {} locuri pentru zborul către {}",
                    numarLocuri, zbor.getDestinatia());
            return true;
        } catch (Exception e) {
            logger.error("Eroare la achiziționarea biletului: {}", e.getMessage());
            return false;
        }
    }

    public ObservableList<Tichet> getUserTickets() {
        // Metodă pentru a obține biletele utilizatorului curent
        // Aici ar trebui să adăugați implementarea
        return FXCollections.observableArrayList();
    }

    // Implementarea metodelor din interfața IAgentiiObserver
    @Override
    public void tichetCumparat(Tichet tichet) throws RuntimeException {
        // Notificarea în cazul în care un alt utilizator a cumpărat un bilet
        logger.info("Notificare: Un bilet a fost cumpărat pentru zborul către {}",
                tichet.getZbor().getDestinatia());

        // Aici puteți adăuga logica pentru a actualiza interfața utilizatorului
        if (homeController != null) {
            // Apelați o metodă din homeController pentru a actualiza UI-ul
        }
    }

    @Override
    public void loggedOut() throws RuntimeException {
        // Notificare când alt utilizator s-a deconectat
        logger.info("Notificare: Un utilizator s-a deconectat");
    }

    // Utilitar pentru afișarea alertelor
    public void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Getter pentru angajatul curent
    public Angajat getCurrentAngajat() {
        return currentAngajat;
    }

    // Metodă pentru a obține data și ora curentă formatată
    public String getCurrentFormattedDateTime() {
        return LocalDateTime.now().format(formatter);
    }
}
