package JsonProtocol;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;

import java.io.Serializable;
import java.util.List;


public class Response implements Serializable {
    private ResponseType type;
    private String errorMessage;
    private OfficePerson officePerson;
    private List<Race> races;
    private List<Participant> participants;
    private List<Team> teams;
    private List<Integer> raceCapacities;
    private Team team;
    private Participant participant;


    public Response() {
    }

    public OfficePerson getOfficePerson() {
        return officePerson;
    }

    public void setOfficePerson(OfficePerson officePerson) {
        this.officePerson = officePerson;
    }

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<Race> getRaces() {
        return races;
    }

    public void setRaces(List<Race> races) {
        this.races = races;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }

    public List<Integer> getRaceCapacities() {
        return raceCapacities;
    }

    public void setRaceCapacities(List<Integer> raceCapacities) {
        this.raceCapacities = raceCapacities;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    @Override
    public String toString() {
        return "JsonProtocol.Response{" +
                "type=" + type +
                ", errorMessage='" + errorMessage + '\'';
    }
}
