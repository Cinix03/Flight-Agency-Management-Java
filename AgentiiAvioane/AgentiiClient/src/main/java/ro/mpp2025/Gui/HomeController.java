package ro.mpp2025.Gui;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiObserver;
import ro.mpp2025.Services.IAgentiiService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class HomeController implements Initializable, IAgentiiObserver {
    private static final Logger logger = LogManager.getLogger(HomeController.class);
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Angajat angajat;
    private IAgentiiService server;

    @FXML
    public TextField numarLocuri;
    @FXML
    public TableView<Zbor> searchedFlightsTable;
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
    public TableColumn<Zbor, String> destinationColumnSearched;
    @FXML
    public TableColumn<Zbor, String> dateTimeColumnSearched;
    @FXML
    public TableColumn<Zbor, String> airportColumnSearched;
    @FXML
    public TableColumn<Zbor, Double> priceColumnSearched;
    @FXML
    public TableColumn<Zbor, Integer> seatsColumnSearched;
    @FXML
    public TableColumn<Zbor, Void> actionsColumnSearched;
    @FXML
    public ComboBox<String> destinationComboBox;
    @FXML
    public ComboBox<String> airportComboBox;
    @FXML
    public DatePicker datePicker;
    @FXML
    public Button searchButton;
    @FXML
    public Button homeButton;
    @FXML
    public Button reservationsButton;
    @FXML
    public Button profileButton;
    @FXML
    public Text userInfoText;
    @FXML
    public Text dateTimeText;

    public HomeController() {
        logger.debug("Constructor HomeController");
    }

    public void setServer(IAgentiiService server) {
        this.server = server;
        logger.debug("Server setat în HomeController");
    }

    public void setComboBoxes() {
        ObservableList<String> destinations = FXCollections.observableArrayList(server.getDestinatii());
        destinationComboBox.setItems(destinations);
        logger.debug("ComboBox-uri populat cu destinații: " + destinations.size());
    }

    public void setAngajat(Angajat angajat) {
        this.angajat = angajat;
        userInfoText.setText(angajat.getUsername());
        dateTimeText.setText(LocalDateTime.now().format(formatter));
        logger.debug("Angajat setat în HomeController: " + angajat.getUsername());
    }

    private void setColumns(TableColumn<Zbor, String> destinationColumn, TableColumn<Zbor, String> dateTimeColumn,
                            TableColumn<Zbor, String> airportColumn, TableColumn<Zbor, Double> priceColumn,
                            TableColumn<Zbor, Integer> seatsColumn, TableColumn<Zbor, Void> actionsColumn) {

        destinationColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDestinatia()));

        dateTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDataSiOraPlecarii().format(formatter)));

        airportColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAeroport()));

        seatsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getNumarLocuriDisponibile()).asObject());

        priceColumn.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getPret()).asObject());

        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button button = new Button("Cumpără");

            {
                button.setOnAction(event -> {
                    Zbor zbor = getTableView().getItems().get(getIndex());
                    handleCumparaClick(zbor);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(button);
                }
            }
        });

        logger.debug("Coloane configurate pentru tabel");
    }

    public void loadFlightData() {
        setColumns(destinationColumn, dateTimeColumn, airportColumn, priceColumn, seatsColumn, actionsColumn);
        setColumns(destinationColumnSearched, dateTimeColumnSearched, airportColumnSearched,
                priceColumnSearched, seatsColumnSearched, actionsColumnSearched);

        List<Zbor> zboruri = server.getZboruriAvailable();
        ObservableList<Zbor> allFlights = FXCollections.observableArrayList(zboruri);
        flightsTable.setItems(allFlights);

        logger.info("Au fost încărcate " + zboruri.size() + " zboruri în tabel");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        logger.debug("INIT: Inițializare HomeController");
    }

    @FXML
    public void handleRefresh(ActionEvent actionEvent) {
        loadFlightData();
        logger.info("Tabel zboruri actualizat");
    }

    @FXML
    public void handleLogout(ActionEvent actionEvent) {
        logout();
        logger.info("Utilizator deconectat");
        ((Node)(actionEvent.getSource())).getScene().getWindow().hide();
    }

    @FXML
    public void handleSearch(ActionEvent actionEvent) {
        String destinatie = destinationComboBox.getSelectionModel().getSelectedItem();
        LocalDate localDate = datePicker.getValue();
        searchedFlightsTable.getItems().clear();

        if (localDate != null && destinatie != null) {
            List<Zbor> zboruri = server.getZboruriDataSiDestinatie(localDate, destinatie);
            ObservableList<Zbor> allFlightsSearched = FXCollections.observableArrayList(zboruri);
            searchedFlightsTable.setItems(allFlightsSearched);
            logger.info("Au fost găsite " + zboruri.size() + " zboruri pentru " + destinatie + " pe data " + localDate);
        } else {
            logger.info("Nu au fost completate toate criteriile de căutare");
        }
    }

    @FXML
    public void handleReset(ActionEvent actionEvent) {
        destinationComboBox.getSelectionModel().clearSelection();
        datePicker.setValue(null);
        searchedFlightsTable.getItems().clear();
        logger.info("Căutare resetată");
    }

    @FXML
    public void handleMyReservations(ActionEvent actionEvent) {
        logger.info("Vizualizare rezervări solicitat");
        // Implementare pentru vizualizarea rezervărilor
    }

    @FXML
    public void handleProfile(ActionEvent actionEvent) {
        logger.info("Vizualizare profil solicitat");
        // Implementare pentru vizualizarea profilului
    }

    @FXML
    public void handleHelp(ActionEvent actionEvent) {
        logger.info("Ajutor solicitat");
        // Implementare pentru ajutor
    }

    private void handleCumparaClick(Zbor zbor) {
        try {
            int numarLocuriDorite = Integer.parseInt(numarLocuri.getText());
            if (numarLocuriDorite > zbor.getNumarLocuriDisponibile()) {
                throw new Exception("Număr de locuri indisponibil");
            }
            logger.info(zbor.getId());
            Tichet tichetDeAdaugat = new Tichet(angajat, zbor, numarLocuriDorite);
            logger.info("Tichet de adaugat: " + tichetDeAdaugat.getId().getFirst().toString() + " " + tichetDeAdaugat.getId().getSecond().toString());
            server.addTichet(tichetDeAdaugat);
            logger.info("Bilet achiziționat: " + numarLocuriDorite + " locuri pentru " + zbor.getDestinatia());

            loadFlightData();
            if (!destinationComboBox.getSelectionModel().isEmpty() && datePicker.getValue() != null) {
                handleSearch(null);
            }
            numarLocuri.clear();

        } catch (Exception e) {
            logger.error("Eroare la cumpărare: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Eroare");
            alert.setHeaderText(null);
            alert.setContentText("Vă rugăm introduceți un NUMĂR valid de locuri");
            alert.showAndWait();
            numarLocuri.clear();
        }
    }

    @Override
    public void tichetCumparat(Tichet tichet) throws RuntimeException {
        Platform.runLater(() -> {
            loadFlightData();
            if(!destinationComboBox.getSelectionModel().isEmpty() && datePicker.getValue() != null) {
                handleSearch(null);
            }
            logger.info("Notificare: Un bilet a fost cumpărat pentru zborul către "
                    + tichet.getZbor().getDestinatia());
        });
    }

    @Override
    public void loggedOut() throws RuntimeException {
        logger.info("Notificare: Un utilizator s-a deconectat");
    }

    public void logout() {
        try {
            server.logout(angajat, this);
            logger.info("Deconectare reușită pentru utilizatorul: " + angajat.getUsername());
        } catch (Exception e) {
            logger.error("Eroare la deconectare: " + e.getMessage());
        }
    }
}