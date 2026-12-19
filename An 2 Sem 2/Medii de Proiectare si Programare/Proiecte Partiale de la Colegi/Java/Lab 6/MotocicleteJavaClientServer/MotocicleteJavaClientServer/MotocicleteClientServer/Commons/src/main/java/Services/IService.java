package Services;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;
import Exceptions.ServiceException;
import observer.Observer;
import observer.event.EntityChangeEvent;

import java.util.List;

public interface IService {

    public OfficePerson logIn(String username, String password, Observer<EntityChangeEvent<?>> client);

    public OfficePerson logOut(OfficePerson officePerson, Observer<EntityChangeEvent<?>> client);

    public List<Integer> engineCapacities();

    public List<Race> racesByEngineCapacities(int engineCapacities);

    public Iterable<Team> getAllTeams();

    public Team getTeamByName(String name);

    public Participant saveParticipant(int engineCapacity, String name, String CNP, long teamId, long raceId);

    public Participant updateParticipant(Participant p , long teamId);

}
