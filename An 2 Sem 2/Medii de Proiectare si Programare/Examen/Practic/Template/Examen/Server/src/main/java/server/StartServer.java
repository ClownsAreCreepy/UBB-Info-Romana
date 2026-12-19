package server;

import domain.User;
import network.utils.AbstractServer;
import network.utils.JsonConcurrentServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repo.user.UserHibernateRepository;
import repo.user.UserRepository;
import server.service.Service;
import services.IServices;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.Properties;

public class StartServer {
    private static final int DEFAULT_PORT = 55556; // Updated to match your properties!
    private static Logger logger = LogManager.getLogger(StartServer.class);

    public static void main(String[] args) {
        Properties serverProps = new Properties();
        try {
            serverProps.load(StartServer.class.getResourceAsStream("/server_props.properties"));
            logger.info("Server properties loaded: {}", serverProps);
        } catch (IOException e){
            logger.error(e.getMessage());
            return;
        }

        UserRepository userRepo = new UserHibernateRepository();
        // GameRepository gameRepo = new GameDbHibernateRepository();

        IServices service = new Service(userRepo);

        int appServerPort = DEFAULT_PORT;
        try {
            appServerPort = Integer.parseInt(serverProps.getProperty("server.port"));
        } catch (NumberFormatException e) {
            logger.error("Wrong Port Number: {}", e.getMessage());
            logger.debug("Using default port: {}", DEFAULT_PORT);
        }

        logger.debug("Starting server on port: {}", appServerPort);

        AbstractServer server = new JsonConcurrentServer(appServerPort, service);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server: {}", e.getMessage());
        }
    }
}