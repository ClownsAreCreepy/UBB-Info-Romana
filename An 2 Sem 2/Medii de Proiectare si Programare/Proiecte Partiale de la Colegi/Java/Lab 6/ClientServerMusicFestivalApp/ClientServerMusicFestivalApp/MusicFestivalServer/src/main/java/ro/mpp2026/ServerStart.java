package ro.mpp2026;

import domain.validators.SaleValidator;
import interfaces.MusicFestivalServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repository.*;
import ro.mpp2026.service.Service;
import utils.AbstractServer;
import utils.JsonConcurrentServer;

import java.io.File;
import java.io.IOException;
import java.rmi.ServerException;
import java.util.Properties;

public class ServerStart {
    private static int defaultPort = 5555;
    private static Logger logger = LogManager.getLogger(ServerStart.class);

    public static void main(String[] args) {
        Properties serverProps = new Properties();
        try {
            serverProps.load(ServerStart.class.getResourceAsStream("/props.properties"));
            logger.info("Server properties set. {} ", serverProps);
        } catch (IOException e) {
            logger.error("Cannot find chatserver.properties "+e);
            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
            return;
        }

        SaleValidator saleValidator = new SaleValidator();

        UserRepositoryInterface userRepository = new DBUserRepository(serverProps);
        ArtistRepositoryInterface artistRepository = new DBArtistRepository(serverProps);
        ShowRepositoryInterface showRepository = new DBShowRepository(serverProps);
        SaleRepositroyInterface saleRepository = new DBSaleRepository(serverProps);

        MusicFestivalServices service = new Service(userRepository, artistRepository, showRepository, saleRepository, saleValidator);
        int appServerPort = defaultPort;

        try {
            appServerPort = Integer.parseInt(serverProps.getProperty("server.port"));
        }catch (NumberFormatException nef){
            logger.error("Wrong  Port Number"+nef.getMessage());
            logger.debug("Using default port "+defaultPort);
        }
        logger.debug("Starting server on port: "+appServerPort);
        AbstractServer server = new JsonConcurrentServer(appServerPort, service);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server" + e.getMessage());
        }
    }
}