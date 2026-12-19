package Service;

import Domain.OfficePerson;
import Domain.Participant;
import Domain.Race;
import Domain.Team;
import Exceptions.MotocicletaException;
import Exceptions.ServiceException;
import Repository.OfficePersonRepositoryInterface;
import Repository.ParticipantRepositoryInterface;
import Repository.RaceRepositoryInterface;
import Repository.TeamRepositoryInterface;
import Services.IService;
import Validators.Validator;
import observer.Observer;
import observer.event.EntityChangeEvent;
import observer.event.EntityChangeEventType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Service implements IService {

    private final OfficePersonRepositoryInterface officePersonRepository;
    private final ParticipantRepositoryInterface participantRepository;
    private final RaceRepositoryInterface raceRepository;
    private final TeamRepositoryInterface teamRepository;
    private final Validator<Participant> participantValidator;

    private Map<String, Observer<EntityChangeEvent<?>>> loggedOfficePeople;

    private static final Logger logger= LogManager.getLogger();

    public Service(OfficePersonRepositoryInterface officePersonRepository, ParticipantRepositoryInterface participantRepository, RaceRepositoryInterface raceRepository, TeamRepositoryInterface teamRepository, Validator<Participant> participantValidator) {
        this.officePersonRepository = officePersonRepository;
        this.participantRepository = participantRepository;
        this.raceRepository = raceRepository;
        this.teamRepository = teamRepository;
        this.participantValidator = participantValidator;
        loggedOfficePeople = new ConcurrentHashMap<>();
        logger.info("Initializing Service");
    }


//    public OfficePerson logIn(String username, String password) {
//        logger.traceEntry("login with username and password {}", username);
//
//        OfficePerson person = officePersonRepository.findByName(username);
//        if (person.getUsername() == null) {
//            throw new ServiceException("Invalid username");
//        }
//
//        password = Utils.PasswordEncryptor.encryptPassword(password);
//
//        if(!person.getPassword().equals(password)){
//            logger.error("Invalid password");
//            throw new ServiceException("Wrong Password");
//        }
//        logger.traceExit();
//        return person;
//    }

    @Override
    public OfficePerson logIn(String username, String password, Observer<EntityChangeEvent<?>> client) {
        logger.traceEntry("login with username and password {}", username);

        OfficePerson person = officePersonRepository.findByName(username);
        if (person.getUsername() == null) {
            throw new ServiceException("Invalid username");
        }

        //password = Utils.PasswordEncryptor.encryptPassword(password);

        if(!person.getPassword().equals(password)){
            logger.error("Invalid password");
            throw new ServiceException("Wrong Password");
        }

        if (loggedOfficePeople.containsKey(username)) {
            throw new ServiceException("User already logged in");
        }
        loggedOfficePeople.put(username, client);

        logger.traceExit();
        return person;
    }

    @Override
    public OfficePerson logOut(OfficePerson officePerson, Observer<EntityChangeEvent<?>> client) {
        loggedOfficePeople.remove(officePerson.getUsername(), client);
        return officePerson;
    }

    public List<Integer> engineCapacities(){
        logger.traceEntry("get all engine capacities");
        logger.traceExit();
        return raceRepository.engineCapacities();
    }

    public List<Race> racesByEngineCapacities(int engineCapacities){
        logger.traceEntry("get race by engine capacities {}",engineCapacities);
        logger.traceExit();
        return raceRepository.findByEngineCapacity(engineCapacities);
    }

    public Iterable<Team> getAllTeams(){
        logger.traceEntry("get all teams");
        logger.traceExit();
        return teamRepository.findAll();
    }

    public Team getTeamByName(String name){
        logger.traceEntry("get team by name {}", name);
        logger.traceExit();
        return teamRepository.findByName(name);
    }

    public Participant saveParticipant(int engineCapacity, String name, String CNP, long teamId, long raceId){
        logger.traceEntry("save participant {} {} {} {} {}",  engineCapacity, name, CNP, raceId, teamId);
        Participant p = new Participant(0L, engineCapacity, name, CNP, raceId, teamId);
        Race r = raceRepository.findOne(raceId);
        if (r == null) {
            throw new ServiceException("Race not found");
        }
        if(r.getEngineCapacity() != engineCapacity){
            throw new ServiceException("Engine Capacity Mismatch");
        }
        participantValidator.validate(p);
        logger.traceExit();
        notifySaveParticipant(p);
        return participantRepository.save(p);
    }

    public Participant updateParticipant(Participant p , long teamId){
        logger.traceEntry("update participant {} {}",  p, teamId);
        p.setTeamId(teamId);
        participantValidator.validate(p);
        logger.traceExit();
        notifyUpdateParticipant(p);
        return participantRepository.update(p);
    }


    private final int defaultThreadsNo=3;
    private void notifySaveParticipant(Participant p){
        logger.debug("Notify saved participant "+p);
        ExecutorService executor= Executors.newFixedThreadPool(defaultThreadsNo);
        for(var client : loggedOfficePeople.values()){
            if (client!=null)
                executor.execute(() -> {
                    try {
                        logger.debug("Notifying saved participant {}.", client);
                        client.update(new EntityChangeEvent<>(EntityChangeEventType.NEW_PARTICIPANT, p));
                    } catch (MotocicletaException e) {
                        logger.error("Error notifying office people ", e);
                    }
                });
        }
        executor.shutdown();
    }
    private void notifyUpdateParticipant(Participant p){
        logger.debug("Notify update participant "+p);
        ExecutorService executor= Executors.newFixedThreadPool(defaultThreadsNo);
        for(var client : loggedOfficePeople.values()){
            if (client!=null)
                executor.execute(() -> {
                    try {
                        logger.debug("Notifying update participant {}.", client);
                        client.update(new EntityChangeEvent<>(EntityChangeEventType.UPDATED_TEAM, p));
                    } catch (MotocicletaException e) {
                        logger.error("Error notifying office people ", e);
                    }
                });
        }
        executor.shutdown();
    }
}
