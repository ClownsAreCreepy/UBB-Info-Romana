package client;

import client.controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import network.protocol.Proxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.IServices;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class ClientAppStart extends Application {
    private static int defaultAppPort = 55555;
    private static String defaultServer = "localhost";

    private static final Logger logger = LogManager.getLogger(ClientAppStart.class);

    @Override
    public void start(Stage stage) throws Exception {
        logger.debug("In start");
        Properties clientProps = new Properties();
        try {
            clientProps.load(ClientAppStart.class.getResourceAsStream("/client.properties"));
            logger.info("Client properties set {} ", clientProps);
            clientProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find client.properties {}", e.getMessage());
            logger.debug("Looking for client.properties in folder {}", (new File(".")));
        }

        String serverIP = clientProps.getProperty("server.host", defaultServer);
        int serverPort = defaultAppPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("server.port", defaultServer));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number: {}", ex.getMessage());
            logger.debug("Using default port: {}", defaultAppPort);
        }

        logger.info("Using sever IP {}", serverIP);
        logger.info("Using server port {}", serverPort);

        IServices server = new Proxy(serverIP, serverPort);

        stage.setOnCloseRequest(e -> {
            logger.info("Closing application...");
            System.exit(0);
        });

        FXMLLoader loader = new FXMLLoader(ClientAppStart.class.getResource("/views/login-view.fxml"));
        Scene scene = new Scene(loader.load(), 320, 240);
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();

        LoginController loginController = loader.getController();
        loginController.setService(server);
    }
}
