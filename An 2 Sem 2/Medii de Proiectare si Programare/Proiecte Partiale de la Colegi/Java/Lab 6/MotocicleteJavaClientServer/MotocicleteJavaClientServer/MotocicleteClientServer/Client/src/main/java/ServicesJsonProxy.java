import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;
import Exceptions.MotocicletaException;
import JsonProtocol.JsonProtocolUtils;
import JsonProtocol.Request;
import JsonProtocol.Response;
import JsonProtocol.ResponseType;
import Services.IService;

import Utils.PasswordEncryptor;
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
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ServicesJsonProxy implements IService {
    private String host;
    private int port;

    private Observer<EntityChangeEvent<?>> client;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(ServicesJsonProxy.class);

    public ServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses=new LinkedBlockingQueue<Response>();
    }

    private void closeConnection() {
        finished=true;
        try {
            input.close();
            output.close();
            connection.close();
            client=null;
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }

    }

    private void sendRequest(Request request) {
        String reqLine=gsonFormatter.toJson(request);
        try {
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new MotocicletaException("Error sending object "+e);
        }

    }

    private Response readResponse()  {
       Response response=null;
        try{
            response=qresponses.take();

        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
        return response;
    }
    private void initializeConnection() {
        try {
            gsonFormatter=new Gson();
            connection=new Socket(host,port);
            output=new PrintWriter(connection.getOutputStream());
            output.flush();
            input=new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished=false;
            startReader();
        } catch (IOException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }
    private void startReader(){
        Thread tw=new Thread(new ReaderThread());
        tw.start();
    }


    private void handleUpdate(Response response){
        if (response.getType()==ResponseType.SAVED_PARTICIPANT){
            Participant p = response.getParticipant();
            logger.debug("Participant "+p+" has been saved");
            client.update(new EntityChangeEvent<>(EntityChangeEventType.NEW_PARTICIPANT, p));
        }
        if (response.getType()==ResponseType.UPDATED_PARTICIPANT){
            Participant p = response.getParticipant();
            logger.debug("Participant "+p.getName()+" has been updated");
            client.update(new EntityChangeEvent<>(EntityChangeEventType.UPDATED_TEAM, p));
        }
    }

    private boolean isUpdate(Response response){
        return response.getType()== ResponseType.SAVED_PARTICIPANT || response.getType()== ResponseType.UPDATED_PARTICIPANT;
        //return false;
    }

    @Override
    public OfficePerson logIn(String username, String password, Observer<EntityChangeEvent<?>> client) {
        initializeConnection();
        logger.traceEntry("Initialized the connection");
        password = PasswordEncryptor.encryptPassword(password);
        OfficePerson of = new OfficePerson(0L,username,password);
        Request req= JsonProtocolUtils.createLoginRequest(of);
        logger.traceEntry("Created request");
        sendRequest(req);
        logger.traceEntry("Sent request");
        Response response=readResponse();
        logger.traceEntry("Received response ", response.getType().toString());
        if (response.getType()== ResponseType.LOGIN_SUCCESS){
            this.client=client;
            return response.getOfficePerson();
        }
//        if (response.getType()== ResponseType.OK){
//            this.client=client;
//            return;
//        }
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();
            closeConnection();
            throw new MotocicletaException(err);
        }
        return  null;
    }

    @Override
    public OfficePerson logOut(OfficePerson officePerson, Observer<EntityChangeEvent<?>> client) {
        Request req=JsonProtocolUtils.createLogoutRequest(officePerson);
        sendRequest(req);
        Response response=readResponse();
        closeConnection();
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();//data().toString();
            throw new MotocicletaException(err);
        }
        return officePerson;
    }

    @Override
    public List<Integer> engineCapacities() {

        Request req = JsonProtocolUtils.createGetEngineCapacitiesRequest();
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()==ResponseType.RETURN_ENGINE_CAPACITIES){
            return response.getRaceCapacities();
        }
        return null;
    }

    @Override
    public List<Race> racesByEngineCapacities(int engineCapacities) {
        Request req = JsonProtocolUtils.createGetRacesByCapacityRequest(engineCapacities);
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()==ResponseType.RETURN_RACES_BY_CAPACITY){
            return response.getRaces();
        }
        return null;
    }

    @Override
    public Iterable<Team> getAllTeams() {
        Request req = JsonProtocolUtils.createGetAllTeamsRequest();
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()==ResponseType.RETURN_TEAMS){
            return response.getTeams();
        }
        return null;
    }

    @Override
    public Team getTeamByName(String name) {
        Request req = JsonProtocolUtils.createGetTeamRequest(name);
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()==ResponseType.RETURN_TEAM_BY_NAME){
            return response.getTeam();
        }
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();
            //closeConnection();
            throw new MotocicletaException(err);
        }
        return null;
    }

    @Override
    public Participant saveParticipant(int engineCapacity, String name, String CNP, long teamId, long raceId) {
        Participant p = new Participant(0L, engineCapacity, name, CNP, raceId, teamId);
        Request req = JsonProtocolUtils.createSaveParticipantRequest(p);
        sendRequest(req);
        Response response=readResponse();
//        if (response.getType()==ResponseType.SAVED_PARTICIPANT){
//            return response.getParticipant();
//        }
        if (response.getType()==ResponseType.OK){
            return null;
        }
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();
            //closeConnection();
            throw new MotocicletaException(err);
        }
        return null;
    }

    @Override
    public Participant updateParticipant(Participant p, long teamId) {
        Request req = JsonProtocolUtils.createUpdateParticipantRequest(p, teamId);
        sendRequest(req);
        Response response=readResponse();
        if (response.getType()==ResponseType.OK){
            return null;
        }
//        if (response.getType()==ResponseType.UPDATED_PARTICIPANT){
//            return response.getParticipant();
//        }
        if (response.getType()== ResponseType.ERROR){
            String err=response.getErrorMessage();
            //closeConnection();
            throw new MotocicletaException(err);
        }
        return null;
    }

    private class ReaderThread implements Runnable{
        public void run() {
            while(!finished){
                try {
                    String responseLine=input.readLine();
                    logger.debug("response received {}",responseLine);
                    Response response=gsonFormatter.fromJson(responseLine, Response.class);
                    if (isUpdate(response)){
                        handleUpdate(response);
                    }else{
                        try {
                            System.out.println(response);
                            qresponses.put(response);
                        } catch (InterruptedException e) {
                            logger.error(e);
                            logger.error(e.getStackTrace());
                        }
                    }
                } catch (IOException e) {
                    logger.error("Reading error "+e);
                }
            }
        }
    }
}
