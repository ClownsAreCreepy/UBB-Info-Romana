package Repository;

import Domain.Participant;

import java.util.List;

public interface ParticipantRepositoryInterface extends Repository<Long, Participant> {

    List<Participant> filterByTeam(long teamId);

}
