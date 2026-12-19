package controller;

import exceptions.GeneralPurposeException;
import interfaces.Observer;
import interfaces.ObserverMethodType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import domain.User;
import interfaces.MusicFestivalServices;

import java.io.IOException;

public class LoginController implements Observer {
    private MusicFestivalServices server;
    private static final Logger logger= LogManager.getLogger();

    @FXML
    private GridPane gridPane;

    @FXML
    private Label usernameLabel;
    @FXML
    private Label passwordLabel;

    @FXML
    private TextField usernameTextField;
    @FXML
    private PasswordField passwordPasswordField;

    @FXML
    private Button submitButton;

    @FXML
    private Dialog<String> errorDialog;

    public void setService(MusicFestivalServices server) {
        this.server = server;
    }

    @FXML
    public void initialize(){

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

    public void onLogInClick(ActionEvent e) throws IOException {
        logger.traceEntry();

        String username = usernameTextField.getText();
        String password = passwordPasswordField.getText();

        if(username.isEmpty()){
            displayError("Username-ul este vid!");

            logger.traceExit();
            return;
        }

        User user;
        FXMLLoader fxmlLoader =  new FXMLLoader(getClass().getResource("../../../resources/main/fxml_files/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        MainController controller = fxmlLoader.getController();

        try {
            user = server.login(username, password, controller);
        }
        catch(GeneralPurposeException ex) {
            displayError(ex.getMessage());
            return;
        }

        //deschidem fereastra principala
        controller.setService(server, user);
        var stage = new Stage();
        stage.setTitle("MusicFestivalApp");
        stage.setScene(scene);

        stage.show();

        //inchidem fereastra curenta
        final Node source = (Node) e.getSource();
        final Stage toClose = (Stage) source.getScene().getWindow();
        toClose.close();

        logger.traceExit();
     }

    @Override
    public void update(ObserverMethodType type, Object data) {

    }
}
