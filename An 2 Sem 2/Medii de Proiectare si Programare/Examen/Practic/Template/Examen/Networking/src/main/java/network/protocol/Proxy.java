package network.protocol;

import domain.User;
import domain.Game;
import generated.ProtoFile;
import network.exceptions.CommunicationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.IObserver;
import services.IServices;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Proxy implements IServices {
    private String host;
    private int port;
    private IObserver client;

    private InputStream input;
    private OutputStream output;
    private Socket connection;

    private BlockingQueue<ProtoFile.Response> qresponses;
    private volatile boolean finished;

    private static final Logger logger = LogManager.getLogger(Proxy.class);

    public Proxy(String host, int port) {
        this.host = host;
        this.port = port;
        this.qresponses = new LinkedBlockingQueue<>();
    }

    public void setObserver(IObserver observer) {
        this.client = observer;
    }

    private void initializeConnection() {
        try {
            connection = new Socket(host, port);
            output = connection.getOutputStream();
            input = connection.getInputStream();
            finished = false;
            startReader();
        } catch (IOException e) {
            logger.error("Connection error: {}", e.getMessage());
        }
    }

    private void startReader() {
        Thread thread = new Thread(new ReaderThread());
        thread.setDaemon(true);
        thread.start();
    }

    private void sendRequest(ProtoFile.Request request) {
        try {
            synchronized (output) {
                request.writeDelimitedTo(output);
                output.flush();
            }
        } catch (IOException e) {
            throw new CommunicationException("Error sending request: " + e.getMessage());
        }
    }

    private ProtoFile.Response readResponse() {
        ProtoFile.Response response = null;
        try {
            response = qresponses.take();
        } catch (InterruptedException e) {
            logger.error("Error reading from queue: {}", e.getMessage());
        }
        return response;
    }

    private void closeConnection() {
        finished = true;
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null) connection.close();
            client = null;
        } catch (IOException e) {
            logger.error("Error while closing connection: {}", e.getMessage());
        }
    }

    private class ReaderThread implements Runnable {
        @Override
        public void run() {
            while (!finished) {
                try {
                    ProtoFile.Response response = ProtoFile.Response.parseDelimitedFrom(input);
                    if (response == null) {
                        logger.info("Server closed connection.");
                        break;
                    }

                    // Push notification handler
                    if (response.getType() == ProtoFile.Response.Type.UpdateGame) {
                        handleUpdate(response);
                    } else {
                        qresponses.put(response);
                    }
                } catch (IOException | InterruptedException e) {
                    if (!finished) logger.error("Reading error: {}", e.getMessage());
                }
            }
            closeConnection();
        }
    }

    private void handleUpdate(ProtoFile.Response response) {
        Game game = ProtoUtils.toModelGame(response.getUpdatedGame());
        try {
            client.notifyUpdate(); // Trigger the generic UI update on the client
        } catch (Exception e) {
            logger.error("Update handling error: {}", e.getMessage());
        }
    }

    // Service Implementation

    @Override
    public User login(String username, IObserver window) throws Exception {
        initializeConnection();
        User user = new User(-1L, username);
        sendRequest(ProtoUtils.createLoginRequest(user));

        ProtoFile.Response response = readResponse();
        if (response.getType() == ProtoFile.Response.Type.Login) {
            this.client = window;
            return ProtoUtils.toModelUser(response.getUser());
        }

        String err = response.getErrorMessage();
        closeConnection();
        throw new Exception(err);
    }

    @Override
    public void logout(String username, IObserver window) throws Exception {
        sendRequest(ProtoUtils.createLogoutRequest(username));
        ProtoFile.Response response = readResponse();
        closeConnection();
        if (response.getType() == ProtoFile.Response.Type.Error)
            throw new Exception(response.getErrorMessage());
    }

    // MID-EXAM: Add your specific network translation methods here!
    // Example:
    // @Override
    // public void makeMove(Player player, Move move) {
    //      sendRequest(ProtoUtils.createMakeMoveRequest(player, move));
    //      ProtoFile.Response response = readResponse(); ...
    // }
}