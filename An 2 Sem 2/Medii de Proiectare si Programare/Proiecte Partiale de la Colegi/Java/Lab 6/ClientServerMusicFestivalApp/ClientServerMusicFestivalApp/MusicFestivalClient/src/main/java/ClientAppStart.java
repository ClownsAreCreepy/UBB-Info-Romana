import controller.LoginController;
import interfaces.MusicFestivalServices;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.core.time.MutableInstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import protocol.Proxy;
import utils.HashingUtils;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class ClientAppStart extends Application {
    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    private static final Logger log = LoggerFactory.getLogger(ClientAppStart.class);

    @Override
    public void start(Stage stage) throws Exception {
        log.debug("In start");
        Properties clientProps = new Properties();
        try {
            clientProps.load(ClientAppStart.class.getResourceAsStream("/props.properties"));
            log.info("Client properties set {} ",clientProps);
            clientProps.list(System.out);
        } catch (IOException e) {
            log.error("Cannot find chatclient.properties " + e);
            log.debug("Looking for chatclient.properties in folder {}",(new File(".")).getAbsolutePath());
            return;
        }
        String serverIP = clientProps.getProperty("server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("server.port"));
        } catch (NumberFormatException ex) {
            log.error("Wrong port number " + ex.getMessage());
            log.debug("Using default port: " + defaultChatPort);
        }
        log.info("Using server IP " + serverIP);
        log.info("Using server port " + serverPort);


        log.debug(HashingUtils.getHashString("minimus"));
        MusicFestivalServices server = new Proxy(serverIP, serverPort);

        FXMLLoader fxmlLoader = new FXMLLoader(ClientAppStart.class.getResource("../../resources/main/fxml_files/login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Log in");
        stage.setScene(scene);
        stage.show();

        LoginController loginController = fxmlLoader.getController();
        loginController.setService(server);
    }
}
