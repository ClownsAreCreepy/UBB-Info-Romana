package client.controller;

import domain.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import network.protocol.Proxy;
import services.IObserver;
import services.IServices;

public class DashboardController implements IObserver {
    @FXML
    private Label welcomeLabel;

    private IServices service;
    private User loggedUser;

    public void setService(IServices service, User user) {
        this.service = service;
        this.loggedUser = user;

        if (service instanceof Proxy)
            ((Proxy) service).setObserver(this);

        welcomeLabel.setText("Logged in as: " + loggedUser.getUsername());
    }

    @FXML
    public void handleLogout() {
        try {
            service.logout(loggedUser.getUsername(), this);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login-view.fxml"));
            VBox root = loader.load();

            LoginController controller = loader.getController();
            controller.setService(service);

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
        } catch (Exception e) {
            System.err.println("Logout Error: " + e.getMessage());
        }
    }

    @Override
    public void notifyUpdate() {
        Platform.runLater(() -> {
            // MID-EXAM: Refresh your game UI here when the server tells you something changed!
            System.out.println("Push notification received: Game updated!");
        });
    }
}