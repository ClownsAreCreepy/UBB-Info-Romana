package JsonProtocol;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;

import java.util.List;

public class JsonProtocolUtils {

    public static Response createOkResponse(){
        Response resp=new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }

    public static Response createErrorResponse(String errorMessage){
        Response resp=new Response();
        resp.setType(ResponseType.ERROR);
        resp.setErrorMessage(errorMessage);
        return resp;
    }

    public static Response createLogInResponse(OfficePerson officePerson){
        Response resp=new Response();
        resp.setType(ResponseType.LOGIN_SUCCESS);
        resp.setOfficePerson(officePerson);
        return resp;
    }

    public static Request createLoginRequest(OfficePerson user){
        Request req=new Request();
        req.setType(RequestType.LOGIN);
        req.setOfficePerson(user);
        return req;
    }

    public static Request createLogoutRequest(OfficePerson user){
        Request req=new Request();
        req.setType(RequestType.LOGOUT);
        req.setOfficePerson(user);
        return req;
    }


    public static Request createGetAllTeamsRequest(){
        Request req=new Request();
        req.setType(RequestType.GET_ALL_TEAMS);
        return req;
    }

    public static Response createGetAllTeamsResponse(List<Team> teams){
        Response resp=new Response();
        resp.setType(ResponseType.RETURN_TEAMS);
        resp.setTeams(teams);
        return resp;
    }

    public static Request createGetEngineCapacitiesRequest(){
        Request req=new Request();
        req.setType(RequestType.GET_ENGINE_CAPACITIES);
        return req;
    }

    public static Response createReturnEngineCapacitiesResponse(List<Integer> capacities){
        Response resp=new Response();
        resp.setType(ResponseType.RETURN_ENGINE_CAPACITIES);
        resp.setRaceCapacities(capacities);
        return resp;
    }

    public static Request createGetRacesByCapacityRequest(Integer capacity){
        Request req=new Request();
        req.setType(RequestType.GET_RACES_BY_ENGINE);
        req.setEngineCapacity(capacity);
        return req;
    }

    public static Response createReturnRacesByCapacityResponse(List<Race> races){
        Response resp=new Response();
        resp.setType(ResponseType.RETURN_RACES_BY_CAPACITY);
        resp.setRaces(races);
        return resp;
    }

    public static Request createGetTeamRequest(String teamName){
        Request req=new Request();
        req.setType(RequestType.GET_TEAM_BY_NAME);
        req.setTeamName(teamName);
        return req;
    }

    public static Response createReturnTeamResponse(Team team){
        Response resp=new Response();
        resp.setType(ResponseType.RETURN_TEAM_BY_NAME);
        resp.setTeam(team);
        return resp;
    }

    public static Request createSaveParticipantRequest(Participant participant){
        Request req=new Request();
        req.setType(RequestType.SAVE_PARTICIPANT);
        req.setParticipant(participant);
        return req;
    }
    public static Response createSaveParticipantResponse(Participant participant){
        Response resp=new Response();
        resp.setType(ResponseType.SAVED_PARTICIPANT);
        resp.setParticipant(participant);
        return resp;
    }

    public static Request createUpdateParticipantRequest(Participant participant, long teamId){
        Request req=new Request();
        req.setType(RequestType.UPDATE_PARTICIPANT);
        req.setParticipant(participant);
        req.setTeamId(teamId);
        return req;
    }
    public static Response createUpdateParticipantResponse(Participant participant){
        Response resp=new Response();
        resp.setType(ResponseType.UPDATED_PARTICIPANT);
        resp.setParticipant(participant);
        return resp;
    }
}
