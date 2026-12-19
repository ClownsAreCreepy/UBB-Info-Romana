import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;
import Exceptions.RepositoryException;
import Exceptions.ServiceException;
import Exceptions.ValidationException;
import JsonProtocol.JsonProtocolUtils;
import JsonProtocol.Request;
import JsonProtocol.RequestType;
import JsonProtocol.Response;
import Services.IService;

import com.google.gson.Gson;
import observer.Observer;
import observer.event.EntityChangeEvent;
import observer.event.EntityChangeEventType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientJsonWorker implements Runnable, Observer<EntityChangeEvent<?>> {
    private IService server;
    private Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(ClientJsonWorker.class);

    public ClientJsonWorker(IService server, Socket connection) {
        this.server = server;
        this.connection = connection;
        gsonFormatter=new Gson();
        try{
            output=new PrintWriter(connection.getOutputStream());
            input=new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected=true;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    public void run() {
        while(connected){
            try {
                String requestLine=input.readLine();
                Request request=gsonFormatter.fromJson(requestLine, Request.class);
                Response response=handleRequest(request);
                if (response!=null){
                    sendResponse(response);
                }
            } catch (IOException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error "+e);
        }
    }

//    public void messageReceived(Message message) throws ChatException {
//
//        JsonProtocol.Response resp= JsonProtocol.JsonProtocolUtils.createNewMessageResponse(message);
//        logger.debug("Message received  "+message);
//        try {
//            sendResponse(resp);
//        } catch (IOException e) {
//            throw new ChatException("Sending error: "+e);
//        }
//    }
//
//    public void friendLoggedIn(User friend) throws ChatException {
//
//        JsonProtocol.Response resp=JsonProtocol.JsonProtocolUtils.createFriendLoggedInResponse(friend);
//        logger.debug("Friend logged in "+friend);
//        try {
//            sendResponse(resp);
//        } catch (IOException e) {
//            logger.error(e);
//            logger.error(e.getStackTrace());
//        }
//    }
//
//    public void friendLoggedOut(User friend) throws ChatException {
//
//        JsonProtocol.Response resp=JsonProtocol.JsonProtocolUtils.createFriendLoggedOutResponse(friend);
//        logger.debug("Friend logged out "+friend);
//        try {
//            sendResponse(resp);
//        } catch (IOException e) {
//            logger.error(e);
//            logger.error(e.getStackTrace());
//        }
//    }

    private static Response okResponse= JsonProtocolUtils.createOkResponse();

    private Response handleRequest(Request request){
       Response response=null;

       if (request.getType()== RequestType.LOGIN){
            logger.debug("Login request ...{}"+request.getOfficePerson());
            OfficePerson of=request.getOfficePerson();

            try {
                OfficePerson officePerson = server.logIn(of.getUsername(), of.getPassword(), this);
                return JsonProtocolUtils.createLogInResponse(officePerson);
            } catch (ServiceException | RepositoryException e) {
                connected=false;
                logger.debug("Could not log in "+e.getMessage());
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
       if (request.getType()== RequestType.LOGOUT) {
            logger.debug("Logout request {}", request.getOfficePerson());
            OfficePerson of=request.getOfficePerson();
            try {
                server.logOut(of, this);
                connected = false;
                return okResponse;

            } catch (ServiceException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
       if (request.getType() == RequestType.GET_ALL_TEAMS){
            logger.debug("Get all teams request");
            List<Team> teams = new ArrayList<>();
            for(Team team:server.getAllTeams()){
                teams.add(team);
            }
            return JsonProtocolUtils.createGetAllTeamsResponse(teams);
        }
       if (request.getType() == RequestType.GET_ENGINE_CAPACITIES){
            logger.debug("Get engine capacities request");
            List<Integer> capacities = server.engineCapacities();
            return JsonProtocolUtils.createReturnEngineCapacitiesResponse(capacities);
        }
       if (request.getType() == RequestType.GET_RACES_BY_ENGINE){
            logger.debug("Get races by engine request {}", request.getEngineCapacity());
            try {
                List<Race> races = server.racesByEngineCapacities(request.getEngineCapacity());
                return JsonProtocolUtils.createReturnRacesByCapacityResponse(races);
            }
            catch (ServiceException | RepositoryException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
       if (request.getType() == RequestType.GET_TEAM_BY_NAME){
            logger.debug("Get team by name request {}", request.getTeamName());
            try {
                Team team = server.getTeamByName(request.getTeamName());
                return JsonProtocolUtils.createReturnTeamResponse(team);
            }
            catch (ServiceException| RepositoryException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
       if (request.getType() == RequestType.SAVE_PARTICIPANT){
            logger.debug("Save participant request {}", request.getParticipant());
            Participant participant = request.getParticipant();
            try {
                Participant p = server.saveParticipant(participant.getEngineCapacity(), participant.getName(), participant.getCnp(), participant.getTeamId(), participant.getRaceId());
                return okResponse;
                //return JsonProtocolUtils.createSaveParticipantResponse(p);
            }
            catch (ServiceException | RepositoryException | ValidationException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
       if (request.getType() == RequestType.UPDATE_PARTICIPANT){
            logger.debug("Update participant request {}", request.getParticipant());
            Participant participant = request.getParticipant();
            try {
                Participant p = server.updateParticipant(participant, request.getTeamId());
                return okResponse;
                //return JsonProtocolUtils.createUpdateParticipantResponse(p);
            }
            catch (ServiceException | RepositoryException | ValidationException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        return response;
    }

    private void sendResponse(Response response) throws IOException{
        String responseLine=gsonFormatter.toJson(response);
        logger.debug("sending response "+responseLine);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

    @Override
    public void update(EntityChangeEvent<?> entityChangeEvent) {
        if (entityChangeEvent.getType()== EntityChangeEventType.NEW_PARTICIPANT){
            Participant p = (Participant)entityChangeEvent.getData();
            Response resp = JsonProtocolUtils.createSaveParticipantResponse(p);
            logger.debug("notify saving participant {}",p.getName());
            try {
                sendResponse(resp);
            }
            catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
        if (entityChangeEvent.getType()== EntityChangeEventType.UPDATED_TEAM){
            Participant p = (Participant)entityChangeEvent.getData();
            Response resp = JsonProtocolUtils.createUpdateParticipantResponse(p);
            logger.debug("notify updating participant {}",p.getName());
            try {
                sendResponse(resp);
            }
            catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
    }
}
