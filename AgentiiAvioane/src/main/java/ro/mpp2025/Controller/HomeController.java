package ro.mpp2025.Controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Service.ZborService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HomeController {
    private static final Logger logger = LogManager.getLogger(HomeController.class);
    private Angajat angajat;
    private ZborService zborService;

    @FXML
    public TableView<Zbor> flightsTable;
    @FXML
    public Button refreshButton;
    @FXML
    public Button logoutButton;
    @FXML
    public TableColumn<Zbor, String> destinationColumn;
    @FXML
    public TableColumn<Zbor, String> dateTimeColumn;
    @FXML
    public TableColumn<Zbor, String> airportColumn;
    @FXML
    public TableColumn<Zbor, Double> priceColumn;
    @FXML
    public TableColumn<Zbor, Integer> seatsColumn;
    @FXML
    public TableColumn<Zbor, Void> actionsColumn;
    @FXML
    public ComboBox<String> destinationComboBox;
    @FXML
    public ComboBox<String> airportComboBox;
    @FXML
    public DatePicker datePicker;
    @FXML
    public TextField priceField;
    @FXML
    public Button searchButton;
    @FXML
    public Button resetButton;
    @FXML
    public Button homeButton;
    @FXML
    public Button reservationsButton;
    @FXML
    public Button profileButton;
    @FXML
    public Button helpButton;
    @FXML
    public Text userInfoText;
    @FXML
    public Text dateTimeText;

    private ObservableList<Zbor> allFlights;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public HomeController() {

    }


    public void setZborService(ZborService zborService) {
        this.zborService = zborService;
    }

    public void setAngajat(Angajat angajat) {
        this.angajat = angajat;
    }

    public void fillTable() {
        destinationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDestinatia()));
        dateTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDataSiOraPlecarii().format(formatter)));
        airportColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAeroport()));
        seatsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getNumarLocuriDisponibile()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPret()).asObject());

    }

    private void loadFlightData() {

        List<Zbor> zboruri = new ArrayList<>();
        zboruri = zborService.getZboruri();

        allFlights = FXCollections.observableArrayList(zboruri);
        flightsTable.setItems(allFlights);

        logger.info("Au fost încărcate " + zboruri.size() + " zboruri în tabel");
    }

    public void initialize() {
        fillTable();
        loadFlightData();
    }

    @FXML
    public void handleRefresh() {
        fillTable();
        loadFlightData();
    }

    @FXML
    public void handleLogout() {
    }

    @FXML
    public void handleSearch() {
    }

    @FXML
    public void handleReset() {
    }

    @FXML
    public void handleMyReservations() {
    }

    @FXML
    public void handleProfile() {
    }

    @FXML
    public void handleHelp() {
    }

}
