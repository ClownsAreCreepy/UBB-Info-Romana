package JsonProtocol;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;
import java.util.List;

public class Request {
    private RequestType type;
    private OfficePerson officePerson;
    private List<Race> races;
    private List<Participant> participants;
    private List<Team> teams;
    private List<Integer> raceCapacities;
    private Team team;
    private Participant participant;
    private int engineCapacity;
    private String teamName;
    private long teamId;


    public Request(){}
    public RequestType getType() {
        return type;
    }
    public void setType(RequestType type) {
        this.type = type;
    }

    public long getTeamId() {
        return teamId;
    }

    public void setTeamId(long teamId) {
        this.teamId = teamId;
    }

    public OfficePerson getOfficePerson() {
        return officePerson;
    }

    public void setOfficePerson(OfficePerson officePerson) {
        this.officePerson = officePerson;
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(int engineCapacity) {
        this.engineCapacity = engineCapacity;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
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
        return "JsonProtocol.Request{" +
                "type=" + type;
    }
}
