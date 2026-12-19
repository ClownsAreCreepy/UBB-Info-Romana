package Domain;

import java.util.ArrayList;
import java.util.List;

public class Team extends Entity<Long> {

    private String name;
    private List<Participant> participants;

    public Team(Long id, String name, List<Participant> participants) {
        super(id);
        this.name = name;
        this.participants = participants;
    }
    public Team(Long id, String name) {
        super(id);
        this.name = name;
        this.participants = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    @Override
    public String toString() {
//        return "Team{" +
//                "name='" + name + '\'' +
//                ", participants=" + participants +
//                '}';
        return name;
    }
}
