package controller;

import exceptions.GeneralPurposeException;
import interfaces.MusicFestivalServices;
import interfaces.Observer;
import interfaces.ObserverMethodType;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import domain.Sale;
import domain.Show;
import domain.User;
import domain.validators.ValidationException;
import exceptions.ServiceException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class MainController implements Observer {
    private MusicFestivalServices service;
    private User loggedUser;
    private ObservableList<Show> showModel =  FXCollections.observableArrayList();
    private ObservableList<Sale> saleModel = FXCollections.observableArrayList();
    private ObservableList<Show> filteredShowModel = FXCollections.observableArrayList();
    private static final Logger logger= LogManager.getLogger();

    @FXML
    private Button logoutButton;

    @FXML
    private TableView<Show> mainShowTableView;
    @FXML
    private TableColumn<Show, String> artistNameTableColumn;
    @FXML
    private TableColumn<Show, LocalDateTime> dateTableColumn;
    @FXML
    private TableColumn<Show, String> locationTableColumn;
    @FXML
    private TableColumn<Show, Integer> numberOfAvailableSeatsColumn;
    @FXML
    private TableColumn<Show, Integer> numberOfTakenSeatsColumn;

    @FXML
    private TableView<Show> filteredShowTableView;
    @FXML
    private TableColumn<Show, String> filteredArtistTableColumn;
    @FXML
    private TableColumn<Show, String> filteredLocationTableColumn;
    @FXML
    private TableColumn<Show, String> filteredHourTableColumn;
    @FXML
    private TableColumn<Show, Integer> filteredNumberOfAvailableSeatsTableColumn;

    @FXML
    private DatePicker filterByDateDatePicker;

    @FXML
    private TableView<Sale> saleTableView;
    @FXML
    private TableColumn<Sale, String> clientNameTableColumn;
    @FXML
    private TableColumn<Sale, Integer> numberOfSeatsTableColumn;
    @FXML
    private TableColumn<Sale, Integer> showIdTableColumn;

    @FXML
    private GridPane buyTicketGridPane;

    @FXML
    private Label buyTicketLabel;
    @FXML
    private Label clientNameLabel;
    @FXML
    private Label nunmberOfSeatsLabel;

    @FXML
    private TextField clientNameTextField;
    @FXML
    private TextField numberOfSeatsTextField;

    @FXML
    private Button buyTicketButton;

    @FXML
    private Label modifySaleLabel;
    @FXML
    private Label updateNumberOfSeatsLabel;
    @FXML
    private TextField updateNumberOfSeatsTextField;
    @FXML
    private Button updateNumberOfSeatsButton;

    @FXML
    private Dialog<String> errorDialog;

    public void setService(MusicFestivalServices service, User user) {
        this.service = service;
        this.loggedUser = user;

        initShowModel();
        initSaleModel();
    }

    private void displayError(String error){
        logger.traceEntry();

        errorDialog = new Dialog<>();
        errorDialog.setContentText(error);
        errorDialog.setTitle("Eroare!");
        errorDialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        errorDialog.show();

        logger.traceExit();
    }

    @FXML
    public void initialize() {
        logger.traceEntry();

        //shows table
        artistNameTableColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getArtist().getName());
        });

        dateTableColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        locationTableColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        numberOfAvailableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfAvailableSeats"));
        numberOfTakenSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfTakenSeats"));

        numberOfAvailableSeatsColumn.setCellFactory(column -> new TableCell<Show, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.toString());
                    if(item == 0)
                        setStyle("-fx-background-color: tomato;");
                }
            }
        });

        mainShowTableView.setItems(showModel);



        //filtered shows table
        filteredArtistTableColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getArtist().getName());
        });

        filteredHourTableColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getDate().getHour() + ":" + cellData.getValue().getDate().getMinute());
        });
        filteredLocationTableColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        filteredNumberOfAvailableSeatsTableColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfAvailableSeats"));

        filteredShowTableView.setItems(filteredShowModel);

        //+datePicker shenanigans
        filterByDateDatePicker.valueProperty().addListener((ov, oldValue, newValue) -> {
            if(newValue != null) {
                initFilteredShowModel(newValue);
            }
            else{
                filteredShowModel.clear();
            }
        });

        //sales table
        showIdTableColumn.setCellValueFactory(cellData -> {
            return new SimpleIntegerProperty(cellData.getValue().getShow().getId()).asObject();
        });
        clientNameTableColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        numberOfSeatsTableColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfSeats"));

        saleTableView.setItems(saleModel);

        logger.traceExit();
    }

    private void initShowModel() {
        logger.traceEntry();

        showModel.clear();
        mainShowTableView.refresh();
        var shows = StreamSupport.stream(service.findAllShows().spliterator(), false)
                .collect(Collectors.toList());

        showModel.setAll(shows);

        logger.traceExit();
    }

    private void initSaleModel(){
        logger.traceEntry();

        saleModel.clear();
        var sales = StreamSupport.stream(service.findAllSales().spliterator(), false)
                .collect(Collectors.toList());

        saleModel.setAll(sales);
        logger.traceExit();
    }

    private void initFilteredShowModel(LocalDate date) {
        logger.traceEntry();

        filteredShowModel.clear();

        var shows = service.findAllShowsByDate(date);
        filteredShowModel.setAll(shows);

        logger.traceExit();
    }

    public void onLogoutClick(ActionEvent event) throws IOException {
        logger.traceEntry();

        try {
            service.logout(loggedUser, this);
        }
        catch(GeneralPurposeException ex) {
            displayError(ex.getMessage());
        }

        FXMLLoader fxmlLoader =  new FXMLLoader(getClass().getResource("../../../resources/main/fxml_files/login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        LoginController controller = fxmlLoader.getController();
        controller.setService(service);

        var stage = new Stage();
        stage.setTitle("Login");
        stage.setScene(scene);

        stage.show();

        final Node source = (Node) event.getSource();
        final Stage toClose = (Stage) source.getScene().getWindow();
        toClose.close();

        logger.traceExit();
    }

    public void onBuyTicketClick(ActionEvent event) {
        logger.traceEntry();

        Show show;
        String clientName = clientNameTextField.getText();
        int numberOfSeats;

        if(!mainShowTableView.getSelectionModel().getSelectedIndices().isEmpty()) {
            int index = mainShowTableView.getSelectionModel().getSelectedIndices().get(0);
            show = mainShowTableView.getItems().get(index);
        }
        else {
            displayError("Selectati un show!");

            logger.traceExit();
            return;
        }

        try{
            numberOfSeats = Integer.parseInt(numberOfSeatsTextField.getText());
        }
        catch (NumberFormatException e) {
            displayError("Introduceti un numar intreg!");

            logger.traceExit();
            return;
        }

        try {
            service.saveSale(clientName, numberOfSeats, show.getId());
        }
        catch (GeneralPurposeException e) {
            displayError(e.getMessage());

            logger.traceExit();
            return;
        }
        catch(ValidationException e) {
            displayError(e.getMessage());

            logger.traceExit();
            return;
        }

        logger.traceExit();
    }

    public void onUpdateTicketClick(ActionEvent event) {
        logger.traceEntry();

        Sale sale;
        int newNumberOfSeats;

        if(!saleTableView.getSelectionModel().getSelectedIndices().isEmpty()) {
            int index = saleTableView.getSelectionModel().getSelectedIndices().get(0);
            sale = saleTableView.getItems().get(index);
        }
        else {
            displayError("Selectati o tranzactie!");

            logger.traceExit();
            return;
        }

        try {
            newNumberOfSeats = Integer.parseInt(updateNumberOfSeatsTextField.getText());
        }
        catch (NumberFormatException e) {
            displayError("Introduceti un numar intreg!");

            logger.traceExit();
            return;
        }

        try {
            service.updateSaleNumberOfSeats(sale.getId(), newNumberOfSeats);
        }
        catch (ValidationException e) {
            displayError(e.getMessage());

            logger.traceExit();
            return;
        }
        catch (GeneralPurposeException e) {
            displayError(e.getMessage());

            logger.traceExit();
            return;
        }

        logger.traceExit();
    }

    private void updateSaleRefreshModel(Object data) {
        List<Integer> date = (List<Integer>)data;
        int saleId = date.get(0);
        int newNumberOfSeats = date.get(1);

        int seatNumberDiff = 0;
        int showId = -1;

        for(Sale s: saleModel) {
            if(s.getId() == saleId) {
                seatNumberDiff = newNumberOfSeats - s.getNumberOfSeats();
                showId = s.getShow().getId();
                s.setNumberOfSeats(newNumberOfSeats);
            }
        }

        logger.debug("Diferenta de locuri: " + seatNumberDiff);
        logger.debug("Id show: " + showId);

        for(int i = 0; i < showModel.size(); i++) {
            var curr = showModel.get(i);
            if(curr.getId() == showId){
                int oldVal = curr.getNumberOfAvailableSeats();
                curr.setNumberOfAvailableSeats(oldVal - seatNumberDiff);

                oldVal = curr.getNumberOfTakenSeats();
                curr.setNumberOfTakenSeats(oldVal + seatNumberDiff);
            }
        }

        for(int i = 0; i < filteredShowModel.size(); i++) {
            var curr = showModel.get(i);
            if(curr.getId() == showId){
                int oldVal = curr.getNumberOfAvailableSeats();
                curr.setNumberOfAvailableSeats(oldVal - seatNumberDiff);

                oldVal = curr.getNumberOfTakenSeats();
                curr.setNumberOfTakenSeats(oldVal + seatNumberDiff);
            }
        }

        mainShowTableView.refresh();
        saleTableView.refresh();
        filteredShowTableView.refresh();
    }

    private void saveSaleRefreshModels(Object data) {
        Sale newSale = (Sale)data;

        saleModel.add(newSale);
        int showId = newSale.getShow().getId();

        for(Show s: showModel) {
            if(s.getId() == showId) {
                int oldValue = s.getNumberOfAvailableSeats();
                s.setNumberOfAvailableSeats(oldValue - newSale.getNumberOfSeats());

                oldValue = s.getNumberOfTakenSeats();
                s.setNumberOfTakenSeats(oldValue + newSale.getNumberOfSeats());
            }
        }

        for(Show s: filteredShowModel) {
            if(s.getId() == showId) {
                int oldValue = s.getNumberOfAvailableSeats();
                s.setNumberOfAvailableSeats(oldValue - newSale.getNumberOfSeats());

                oldValue = s.getNumberOfTakenSeats();
                s.setNumberOfTakenSeats(oldValue + newSale.getNumberOfSeats());
            }
        }

        mainShowTableView.refresh();
        saleTableView.refresh();
        filteredShowTableView.refresh();
    }

    @Override
    public void update(ObserverMethodType type, Object data) {
        logger.traceEntry();
        logger.debug(type);

        if(type.equals(ObserverMethodType.UPDATE_SALE)) {
            updateSaleRefreshModel(data);
        }
        else if(type.equals(ObserverMethodType.SAVE_SALE)){
            saveSaleRefreshModels(data);
        }
    }
}
