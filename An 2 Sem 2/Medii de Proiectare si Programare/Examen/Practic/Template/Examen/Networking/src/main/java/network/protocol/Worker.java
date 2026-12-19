package network.protocol;

import domain.User;
import domain.Game;
import generated.ProtoFile;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import services.IObserver;
import services.IServices;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class Worker implements IObserver, Runnable {
    private IServices server;
    private Socket connection;

    private InputStream input;
    private OutputStream output;
    private volatile boolean connected;

    private static final Logger logger = LogManager.getLogger(Worker.class);

    public Worker(IServices server, Socket connection) {
        this.server = server;
        this.connection = connection;
        try {
            output = connection.getOutputStream();
            input = connection.getInputStream();
            connected = true;
        } catch (IOException e) {
            logger.error("Error getting streams: {}", e.getMessage());
        }
    }

    private ProtoFile.Response handleRequest(ProtoFile.Request request) {
        logger.debug("Processing request of type: {}", request.getType());

        if (request.getType() == ProtoFile.Request.Type.Login) {
            User user = ProtoUtils.toModelUser(request.getUser());
            try {
                synchronized (server) {
                    User loggedUser = server.login(user.getUsername(), this);
                    return ProtoUtils.createLoginResponse(loggedUser);
                }
            } catch (Exception e) {
                connected = false;
                return ProtoUtils.createErrorResponse(e.getMessage());
            }
        }

        if (request.getType() == ProtoFile.Request.Type.Logout) {
            try {
                synchronized (server) {
                    server.logout(request.getUsername(), this);
                    connected = false;
                    return ProtoUtils.createOkResponse();
                }
            } catch (Exception e) {
                return ProtoUtils.createErrorResponse(e.getMessage());
            }
        }

        // MID-EXAM: Add handling for your specific game requests here!
        /*
        if (request.getType() == ProtoFile.Request.Type.MakeMove) {
            try {
                synchronized (server) {
                    server.makeMove(...);
                    return ProtoUtils.createOkResponse();
                }
            } catch (Exception e) {
                return ProtoUtils.createErrorResponse(e.getMessage());
            }
        }
        */

        return null;
    }

    private void sendResponse(ProtoFile.Response response) {
        logger.debug("Sending response: {}", response.getType());
        synchronized (output) {
            try {
                response.writeDelimitedTo(output);
                output.flush();
            } catch (IOException e) {
                logger.error("Error sending response: {}", e.getMessage());
            }
        }
    }

    @Override
    public void run() {
        logger.info("Worker thread started and listening...");
        while (connected) {
            try {
                ProtoFile.Request request = ProtoFile.Request.parseDelimitedFrom(input);

                if (request == null) {
                    logger.warn("Received null request, connection might be closed.");
                    connected = false;
                    break;
                }

                ProtoFile.Response response = handleRequest(request);

                if (response != null) {
                    sendResponse(response);
                }
            } catch (IOException e) {
                logger.error("Error in worker run loop: {}", e.getMessage());
                connected = false;
            }
        }

        try {
            input.close();
            output.close();
            connection.close();
            logger.info("Connection closed and resources freed.");
        } catch (IOException e) {
            logger.error("Error while closing connection: {}", e.getMessage());
        }
    }

    @Override
    public void notifyUpdate() throws Exception {
        logger.info("Update received. Notifying client...");

        // Mid-Exam: If you need to send actual Game state data back, pass it into this response!
        ProtoFile.Response response = ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.UpdateGame)
                .build();

        try {
            sendResponse(response);
        } catch (Exception e) {
            logger.error("Could not send push notification: {}", e.getMessage());
        }
    }
}