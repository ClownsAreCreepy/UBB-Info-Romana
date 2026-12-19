package utils;

import exceptions.ServiceException;
import interfaces.MusicFestivalServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import protocol.Worker;

import java.io.IOException;
import java.net.Socket;
import java.rmi.ServerException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JsonConcurrentServer extends AbsConcurrentServer {
    private MusicFestivalServices festivalServer;
    private static Logger logger = LogManager.getLogger(JsonConcurrentServer.class);

    public JsonConcurrentServer(int port, MusicFestivalServices festivalServer) {
        super(port);
        this.festivalServer = festivalServer;
        logger.info("JsonConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        Worker worker=new Worker(festivalServer, client);

        Thread tw=new Thread(worker);
        return tw;
    }
}
