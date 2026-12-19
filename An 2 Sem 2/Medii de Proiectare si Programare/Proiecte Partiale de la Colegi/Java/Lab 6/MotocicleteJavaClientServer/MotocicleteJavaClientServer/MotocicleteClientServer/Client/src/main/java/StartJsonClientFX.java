
import Controllers.AdminController;
import Services.IService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartJsonClientFX extends Application {
    private Stage stage;

    private static int defaultChatPort = 55555;
    private static String defaultServer = "localhost";

    private static Logger logger = LogManager.getLogger(StartJsonClientFX.class);

    public void start(Stage stage) throws Exception {
        logger.debug("In start");
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartJsonClientFX.class.getResourceAsStream("/client.properties"));
            logger.info("Client properties set {} ",clientProps);
            clientProps.list(System.out);
        } catch (IOException e) {
            logger.error("Cannot find client.properties " + e);
            logger.debug("Looking for chatclient.properties in folder {}",(new File(".")).getAbsolutePath());
            return;
        }
        String serverIP = clientProps.getProperty("motociclete.server.host", defaultServer);
        int serverPort = defaultChatPort;

        try {
            serverPort = Integer.parseInt(clientProps.getProperty("motociclete.server.port"));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number " + ex.getMessage());
            logger.debug("Using default port: " + defaultChatPort);
        }
        logger.info("Using server IP " + serverIP);
        logger.info("Using server port " + serverPort);

        IService server = new ServicesJsonProxy(serverIP, serverPort);

//        FXMLLoader loader = new FXMLLoader(
//                getClass().getClassLoader().getResource("LoginW.fxml"));
//        Parent root=loader.load();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("admin-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Admin");
        stage.setScene(scene);

        AdminController adminController = fxmlLoader.getController();
        adminController.setService(server);
        stage.show();



//        LoginController ctrl =
//                loader.<LoginController>getController();
//        ctrl.setServer(server);
//
//
//        FXMLLoader cloader = new FXMLLoader(
//                getClass().getClassLoader().getResource("ChatW.fxml"));
//        Parent croot=cloader.load();
//
//
//        ChatController chatCtrl =
//                cloader.<ChatController>getController();
//        chatCtrl.setServer(server);
//
//        ctrl.setChatController(chatCtrl);
//        ctrl.setParent(croot);
//
//        primaryStage.setTitle("MPP chat");
//        primaryStage.setScene(new Scene(root, 300, 130));
//        primaryStage.show();




    }


}
