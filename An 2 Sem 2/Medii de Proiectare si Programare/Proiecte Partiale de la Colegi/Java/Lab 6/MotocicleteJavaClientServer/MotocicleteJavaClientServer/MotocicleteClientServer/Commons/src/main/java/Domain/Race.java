package Domain;

import java.util.ArrayList;
import java.util.List;

public class Race extends Entity<Long> {

    private int engineCapacity;
    private List<Participant>  participants;

    public Race(Long id, int engineCapacity, List<Participant> participants) {
        super(id);
        this.engineCapacity = engineCapacity;
        this.participants = participants;
    }
    public Race(Long aLong, int engineCapacity) {
        super(aLong);
        this.engineCapacity = engineCapacity;
        this.participants = new ArrayList<>();
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(int engineCapacity) {
        this.engineCapacity = engineCapacity;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public void addParticipant(Participant participant) {
        this.participants.add(participant);
    }

    public void removeParticipant(Participant participant) {
        this.participants.remove(participant);
    }

    public int getNumberOfParticipants() {
        return participants.size();
    }

    @Override
    public String toString() {
        return "Race{" +
                "engineCapacity=" + engineCapacity +
                ", participants=" + participants +
                '}';
    }
}
