package network.utils;

import network.protocol.Worker;
import services.IServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

public class JsonConcurrentServer extends AbsConcurrentServer {
    private IServices services;
    private static final Logger logger = LogManager.getLogger(JsonConcurrentServer.class);

    public JsonConcurrentServer(int port, IServices services){
        super(port);
        this.services = services;
        logger.info("JsonConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        Worker worker = new Worker(services, client);
        return  new Thread(worker);
    }
}
