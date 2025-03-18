package ro.mpp2025.Controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Domain.Tichet;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Service.TichetService;
import ro.mpp2025.Service.ZborService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomeController {
    private static final Logger logger = LogManager.getLogger(HomeController.class);
    @FXML
    public TextField numarLocuri;

    private Angajat angajat;
    private ZborService zborService;
    private TichetService tichetService;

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
    private ObservableList<Zbor> allFlightsSearched;
    private ObservableList<String> destinations;
    private ObservableList<String> airports;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public HomeController() {

    }


    public void setZborService(ZborService zborService) {
        this.zborService = zborService;
        fillTable();
        loadFlightData();
        setComboBoxes();
    }

    public void setTichetService(TichetService tichetService) {
        this.tichetService = tichetService;
    }

    private void setComboBoxes(){
        destinations = FXCollections.observableArrayList(zborService.getDestinatii());
        destinationComboBox.setItems(destinations);
        airports = FXCollections.observableArrayList(zborService.getAeroporturi());
        airportComboBox.setItems(airports);
    }

    public void setAngajat(Angajat angajat) {
        userInfoText.setText(angajat.getUsername());
        this.angajat = angajat;
        dateTimeText.setText(LocalDateTime.now().format(formatter));
    }

    public void fillTable() {
        destinationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDestinatia()));
        dateTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDataSiOraPlecarii().format(formatter)));
        airportColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAeroport()));
        seatsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getNumarLocuriDisponibile()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPret()).asObject());
        actionsColumn.setCellFactory(col -> new TableCell<Zbor, Void>() {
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

        destinationColumnSearched.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDestinatia()));
        dateTimeColumnSearched.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDataSiOraPlecarii().format(formatter)));
        airportColumnSearched.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAeroport()));
        seatsColumnSearched.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getNumarLocuriDisponibile()).asObject());
        priceColumnSearched.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPret()).asObject());
        actionsColumnSearched.setCellFactory(col -> new TableCell<Zbor, Void>() {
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
    }

    private void loadFlightData() {

        List<Zbor> zboruri = zborService.getZboruriAvailable();

        allFlights = FXCollections.observableArrayList(zboruri);
        flightsTable.setItems(allFlights);

        logger.info("Au fost încărcate {} zboruri în tabel", zboruri.size());
    }

    public void initialize() {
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
        String destinatie = destinationComboBox.getSelectionModel().getSelectedItem();
        LocalDate localDate = datePicker.getValue();
        searchedFlightsTable.getItems().clear();
        List<Zbor> zboruri = zborService.getZboruriDataSiDestinatie(localDate, destinatie);
        allFlightsSearched = FXCollections.observableArrayList(zboruri);
        searchedFlightsTable.setItems(allFlightsSearched);

        logger.info("Au fost încărcate {} zboruri în tabel", zboruri.size());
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

    private void handleCumparaClick(Zbor zbor) {
        try {
            int numarLocuriDorite = Integer.parseInt(numarLocuri.getText());
            if(numarLocuriDorite > zbor.getNumarLocuriDisponibile()) {
                throw new Exception();
            }
            Tichet tichetDeAdaugat = new Tichet(angajat, zbor, numarLocuriDorite);
            tichetService.addTichet(tichetDeAdaugat);
            loadFlightData();
        }catch (Exception e) {
            logger.error("Eroare la cumparare: {}", e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Va rog introduceti un NUMAR valid");
            alert.showAndWait();
            numarLocuri.clear();
        }
    }

}

