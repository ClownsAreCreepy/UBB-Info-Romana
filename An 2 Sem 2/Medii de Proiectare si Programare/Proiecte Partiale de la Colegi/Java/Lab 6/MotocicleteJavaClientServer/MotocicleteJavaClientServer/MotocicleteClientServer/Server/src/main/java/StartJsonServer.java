import Repository.*;
import Service.Service;
import Services.IService;
import Utils.JdbcUtils;
import Validators.ParticipantValidator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.rmi.ServerException;
import java.util.Properties;

public class StartJsonServer {
    private static int defaultPort=55555;
//    private static Logger logger = LogManager.getLogger(StartObjectServer.class);
    private static Logger logger= LogManager.getLogger();
    public static void main(String[] args) {
        // UserRepository userRepo=new UserRepositoryMock();
//        Properties serverProps=new Properties();
//        try {
//            serverProps.load(StartRpcServer.class.getResourceAsStream("/chatserver.properties"));
//           logger.info("Server properties set. {} ", serverProps);
//            //serverProps.list(System.out);
//        } catch (IOException e) {
//            logger.error("Cannot find chatserver.properties "+e);
//            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
//            return;
//        }

        Properties props=new Properties();
        try {
            props.load(new FileReader("D:\\school\\homework\\MPP\\MotocicleteJavaClientServer\\MotocicleteClientServer\\Server\\src\\main\\resources\\server.properties"));
        } catch (IOException e) {
            System.out.println("Cannot find bd.config "+e);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                System.out.println("In shutdown hook");
                JdbcUtils.closeConnection();

//                Logger logger= LogManager.getLogger();
                logger.info("In shutdown hook");

            }
        }, "Shutdown-thread"));

        OfficePersonRepositoryInterface officePersonRepository = new OfficePeopleDBRepository(props);
        RaceRepositoryInterface raceRepository = new RaceDBRepository(props);
        TeamRepositoryInterface teamRepository = new TeamDBRepository(props);
        ParticipantRepositoryInterface participantRepository = new ParticipantDBRepository(props);

        IService service = new Service(officePersonRepository, participantRepository, raceRepository, teamRepository, new ParticipantValidator());


//        UserRepository userRepo=new UserRepositoryJdbc(serverProps);
//        MessageRepository messRepo=new MessageRepositoryJdbc(serverProps);
//        IChatServices chatServerImpl=new ChatServicesImpl(userRepo, messRepo);
        int serverPort=defaultPort;
        try {
            serverPort = Integer.parseInt(props.getProperty("motociclete.server.port"));
        }catch (NumberFormatException nef){
//            Logger logger= LogManager.getLogger();
            logger.error("Wrong  Port Number"+nef.getMessage());
            logger.debug("Using default port "+defaultPort);
        }
        logger.debug("Starting server on port: "+serverPort);
        AbstractServer server = new JsonConcurrentServer(serverPort, service);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server" + e.getMessage());
        }
    }
}
