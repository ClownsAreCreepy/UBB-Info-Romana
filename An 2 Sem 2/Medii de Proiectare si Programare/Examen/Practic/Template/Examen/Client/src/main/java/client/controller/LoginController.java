package client.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.IObserver;
import services.IServices;

import java.io.IOException;

public class LoginController implements IObserver {
    @FXML
    private TextField usernameField;
    @FXML
    private Label errorLabel;

    private IServices service;
    private static final Logger logger = LogManager.getLogger();

    public void setService(IServices service) {
        this.service = service;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();

        if (username.isEmpty()) {
            errorLabel.setText("Please enter an alias!");
            return;
        }

        try {
            // QUEEN MOVE: Only sending the username and the observer!
            User loggedUser = service.login(username, this);
            if (loggedUser != null) {
                showDashboard(loggedUser);
            }
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            logger.error("Login failed: {}", e.getMessage());
        }
    }

    private void showDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard-view.fxml"));
            AnchorPane root = loader.load();

            DashboardController dashboardController = loader.getController();
            dashboardController.setService(service, user);

            Scene scene = new Scene(root);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Exam Game Dashboard");
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Error loading dashboard!");
            logger.error("Loading dashboard failed: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void notifyUpdate() {
        Platform.runLater(() -> logger.debug("Generic update received on login screen."));
    }
}