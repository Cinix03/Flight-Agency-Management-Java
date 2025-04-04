package ro.mpp2025.Gui;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.*;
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
    @FXML
    public TextField numarLocuri;

    private Angajat angajat;
    private IAgentiiService server;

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

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");


    public void setServer(IAgentiiService server) {
        this.server = server;
    }

    private void setComboBoxes(){
        ObservableList<String> destinations = FXCollections.observableArrayList(server.getDestinatii());
        destinationComboBox.setItems(destinations);
    }

    public void setAngajat(Angajat angajat) {
        userInfoText.setText(angajat.getUsername());
        this.angajat = angajat;
        dateTimeText.setText(LocalDateTime.now().format(formatter));
    }

    private void setColumns(TableColumn<Zbor, String> destinationColumn, TableColumn<Zbor, String> dateTimeColumn
    , TableColumn<Zbor, String> airportColumn, TableColumn<Zbor, Double> priceColumn, TableColumn<Zbor, Integer> seatsColumn, TableColumn<Zbor, Void> actionsColumn) {
        destinationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDestinatia()));
        dateTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDataSiOraPlecarii().format(formatter)));
        airportColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAeroport()));
        seatsColumn.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getNumarLocuriDisponibile()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPret()).asObject());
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
    }

    private void fillTable() {
        setColumns(destinationColumn, dateTimeColumn, airportColumn, priceColumn, seatsColumn, actionsColumn);
    }

    private void fillSecondaryTable(){
        setColumns(destinationColumnSearched, dateTimeColumnSearched, airportColumnSearched, priceColumnSearched, seatsColumnSearched, actionsColumnSearched);
    }

    private void loadFlightData() {

        List<Zbor> zboruri = server.getZboruriAvailable();

        ObservableList<Zbor> allFlights = FXCollections.observableArrayList(zboruri);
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
        fillSecondaryTable();
        String destinatie = destinationComboBox.getSelectionModel().getSelectedItem();
        LocalDate localDate = datePicker.getValue();
        searchedFlightsTable.getItems().clear();
        if(localDate != null && destinatie != null) {
            List<Zbor> zboruri = server.getZboruriDataSiDestinatie(localDate, destinatie);
            ObservableList<Zbor> allFlightsSearched = FXCollections.observableArrayList(zboruri);
            searchedFlightsTable.setItems(allFlightsSearched);
            logger.info("Au fost filtrate {} zboruri în tabel", zboruri.size());

        }
        else{
            logger.info("Nu au fost completate datele");
        }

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
            server.addTichet(tichetDeAdaugat);
            loadFlightData();
            if (!destinationComboBox.getSelectionModel().isEmpty() && datePicker.getValue()!=null) {
                handleSearch();
            }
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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        
    }

    @Override
    public void tichetCumparat(Tichet tichet) throws RuntimeException {
        
    }

    @Override
    public void loggedOut() throws RuntimeException {

    }

    public void logout() {

    }
}

