package Controllers;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;

import Services.IService;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import observer.Observer;
import observer.event.EntityChangeEvent;
import observer.event.EntityChangeEventType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdminController implements Observer<EntityChangeEvent<?>> {

    public TableView<Participant> tableParticipantsByTeam;
    public TableColumn<Participant, String> columnTableParticipantsByTeamName;
    public TableColumn<Participant, Integer> columnTableParticipantsByTeamEngineCapacity;
    public TableView<Race> tableRaces;
    public TableColumn<Race, Long> columnTableRacesRaceId;
    public TableColumn<Race, Integer> columnTableRacesEngineCapacity;
    public TableColumn<Race, Integer> columnTableRacesNoParticipants;
    public ComboBox<Integer> comboBoxSelectEngine;
    private final ObservableList<Integer> modelSelectEngine = FXCollections.observableArrayList();
    public TextField textFieldSearchTeam;
    public TextField textFieldId;
    public TextField textFieldEngineCapacity;
    public TextField textFieldName;
    public TextField textFieldCNP;
    public TextField textFieldRaceId;
    public ComboBox<Team> comboBoxSelectTeam;
    private final ObservableList<Team> modelSelectTeam = FXCollections.observableArrayList();
    public TextField textFieldUsername;
    public PasswordField textFieldPassword;
    public TableView<Participant> tablePartcipantsByRace;
    public TableColumn<Participant, String> columnTableParticipantsByRaceName;
    public TableColumn<Participant, Integer> columnTableParticipantsByRacceEngineCapacity;

    private final ObservableList<Participant> modelParticipantsByTeam = FXCollections.observableArrayList();
    private final ObservableList<Participant> modelParticipantsByRace = FXCollections.observableArrayList();
    private final ObservableList<Race> modelRaces = FXCollections.observableArrayList();
    public Label logedMessage;
    private IService service;
    private OfficePerson currentOfficePerson = null;

    private static final Logger logger= LogManager.getLogger();


    private Race currentRace = null;
    private Team currentTeam = null;


    @FXML
    public void initialize() {
        logger.traceEntry("initialize");
        columnTableParticipantsByRaceName.setCellValueFactory(new PropertyValueFactory<>("name"));
        columnTableParticipantsByRacceEngineCapacity.setCellValueFactory(new PropertyValueFactory<>("engineCapacity"));

        columnTableParticipantsByTeamEngineCapacity.setCellValueFactory(new PropertyValueFactory<>("engineCapacity"));
        columnTableParticipantsByTeamName.setCellValueFactory(new PropertyValueFactory<>("name"));

        columnTableRacesEngineCapacity.setCellValueFactory(new PropertyValueFactory<>("engineCapacity"));
        columnTableRacesRaceId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnTableRacesNoParticipants.setCellValueFactory(
                cellValue->{
            int noParticipants = cellValue.getValue().getNumberOfParticipants();
            return new SimpleObjectProperty<>(noParticipants);
            });

        tablePartcipantsByRace.setItems(modelParticipantsByRace);
        tableRaces.setItems(modelRaces);
        tableParticipantsByTeam.setItems(modelParticipantsByTeam);
        comboBoxSelectEngine.setItems(modelSelectEngine);
        comboBoxSelectTeam.setItems(modelSelectTeam);


        tableRaces.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            Race selectedRace = tableRaces.getSelectionModel().getSelectedItem();
            currentRace = selectedRace;
            modelParticipantsByRace.clear();
            modelParticipantsByRace.setAll(selectedRace.getParticipants());

            textFieldEngineCapacity.setText(String.valueOf(selectedRace.getEngineCapacity()));
            textFieldRaceId.setText(String.valueOf(selectedRace.getId()));
        });

        tablePartcipantsByRace.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            Participant selectedParticipant = tablePartcipantsByRace.getSelectionModel().getSelectedItem();
            textFieldName.setText(selectedParticipant.getName());
            textFieldEngineCapacity.setText(String.valueOf(selectedParticipant.getEngineCapacity()));
            textFieldCNP.setText(String.valueOf(selectedParticipant.getCnp()));
            textFieldId.setText(String.valueOf(selectedParticipant.getId()));
            textFieldRaceId.setText(String.valueOf(selectedParticipant.getId()));
            comboBoxSelectTeam.getSelectionModel().clearSelection();
//            comboBoxSelectTeam.getSelectionModel().select((int) selectedParticipant.getTeamId());
        });

        logger.traceExit();
    }

    public void setService(IService s){
        logger.traceEntry("setService");
        this.service = s;
        //init();
        logger.traceExit();
    }

    public void init(){
        logger.traceEntry("init");
        modelSelectEngine.clear();
        modelSelectEngine.addAll(service.engineCapacities());

        modelSelectTeam.clear();
        modelSelectTeam.add(null);
        for (Team t : service.getAllTeams()){
            modelSelectTeam.add(t);
        }
        logger.traceExit();
    }

    public void onSearch(ActionEvent actionEvent) {
        logger.traceEntry("onSearch");
        if(currentOfficePerson == null){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "YOU ARE NOT LOGGED IN");
            logger.traceExit();
            return;
        }
        String search = textFieldSearchTeam.getText();
        modelParticipantsByTeam.clear();
        Team selectedTeam = null;

        try {
            selectedTeam = service.getTeamByName(search);
            currentTeam = selectedTeam;
        }
        catch (Exception e){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", e.getMessage());
            logger.traceExit();
            return;
        }
        modelParticipantsByTeam.addAll(selectedTeam.getParticipants());
        logger.traceExit();
    }

    public void onAdd(ActionEvent actionEvent) {
        logger.traceEntry("onAdd");
        if(currentOfficePerson == null){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "YOU ARE NOT LOGGED IN");
            logger.traceExit();
            return;
        }
        if(textFieldName.getText().isEmpty() || textFieldCNP.getText().isEmpty() || textFieldRaceId.getText().isEmpty() || textFieldEngineCapacity.getText().isEmpty()) {
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "Fields cannot be empty");
            logger.traceExit();
            return;
        }

        long teamId = 0;
        if(comboBoxSelectTeam.getSelectionModel().getSelectedItem() != null){
            Team selectedTeam = comboBoxSelectTeam.getSelectionModel().getSelectedItem();
            teamId = selectedTeam.getId();
            System.out.println(teamId);
        }

        String name = textFieldName.getText();
        String cnp = textFieldCNP.getText();
        int  engineCapacity = Integer.parseInt(textFieldEngineCapacity.getText());
        long raceId = Long.parseLong(textFieldRaceId.getText());

        try {
            service.saveParticipant(engineCapacity, name, cnp, teamId, raceId);
        }
        catch (Exception e){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", e.getMessage());
            logger.traceExit();
            return;
        }

        init();
        logger.traceExit();
    }

    public void onUpdate(ActionEvent actionEvent) {
        logger.traceEntry("onUpdate");
        if(currentOfficePerson == null){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "YOU ARE NOT LOGGED IN");
            logger.traceExit();
            return;
        }

        if(textFieldId.getText().isEmpty()) {
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "Fields cannot be empty");
            logger.traceExit();
            return;
        }

        long id = Long.parseLong(textFieldId.getText());

        long teamId = 0;
        if(comboBoxSelectTeam.getSelectionModel().getSelectedItem() != null){
            teamId = comboBoxSelectTeam.getSelectionModel().getSelectedItem().getId();
        }

        try {
            Participant p = tablePartcipantsByRace.getSelectionModel().getSelectedItem();
            service.updateParticipant(p, teamId);
        }
        catch (Exception e){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", e.getMessage());
            logger.traceExit();
            return;
        }

        init();
        logger.traceExit();
    }

    public void onLogIn(ActionEvent actionEvent) {
        logger.traceEntry("onLogIn");
        try{
            currentOfficePerson = service.logIn(textFieldUsername.getText(), textFieldPassword.getText(), this);
        }
        catch (Exception e){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", e.getMessage());
            logger.traceExit();
            return;
        }
        logedMessage.setText("Logged in as " + currentOfficePerson.getUsername());
        init();

        logger.traceExit();
    }

    public void onLogOut(ActionEvent actionEvent) {
        logger.traceEntry("onLogOut");
        currentOfficePerson = null;
        logedMessage.setText("You are not logged in");
        logger.traceExit();
    }

    public void onShow(ActionEvent actionEvent) {
        logger.traceEntry("onShow");
        if(currentOfficePerson == null){
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Error", "YOU ARE NOT LOGGED IN");
            logger.traceExit();
            return;
        }

        modelRaces.clear();
        int selectedEngineCapacity = comboBoxSelectEngine.getValue();
        modelRaces.addAll(service.racesByEngineCapacities(selectedEngineCapacity));
        logger.traceExit();
    }

    @Override
    public void update(EntityChangeEvent<?> entityChangeEvent) {
        if (entityChangeEvent.getType()== EntityChangeEventType.UPDATED_TEAM) {
            Participant p = (Participant) entityChangeEvent.getData();
            Platform.runLater(() -> {
                if(currentTeam != null) {
                    if(currentTeam.getParticipants().contains(p)) {
                        if (p.getTeamId() != currentTeam.getId()){
                            currentTeam.removeParticipant(p);
                            modelParticipantsByTeam.remove(p);
                        }
                    }
                    else {
                        if(currentTeam.getId() == p.getTeamId()) {
                            currentTeam.addParticipant(p);
                            modelParticipantsByTeam.add(p);
                        }
                    }
                }
            });
        }
        if (entityChangeEvent.getType()==EntityChangeEventType.NEW_PARTICIPANT){
            Participant p = (Participant) entityChangeEvent.getData();
            Platform.runLater(() -> {
                if(currentRace != null) {
                    if (p.getRaceId() == currentRace.getId()) {
                        currentRace.addParticipant(p);
                        modelParticipantsByRace.add(p);
                    }
                }
            });
        }
    }
}
