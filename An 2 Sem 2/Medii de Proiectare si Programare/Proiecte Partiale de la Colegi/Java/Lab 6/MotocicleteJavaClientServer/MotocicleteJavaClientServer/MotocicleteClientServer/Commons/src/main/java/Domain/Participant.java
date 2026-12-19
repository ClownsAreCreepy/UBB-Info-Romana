package Domain;

import java.util.Objects;

public class Participant extends Entity<Long>{

    private int engineCapacity;
    private String name;
    private String cnp;
    private long raceId;
    private long teamId;

    public Participant(Long id, int engineCapacity, String name, String cnp, long raceId) {
        super(id);
        this.engineCapacity = engineCapacity;
        this.name = name;
        this.cnp = cnp;
        this.raceId = raceId;
        teamId = -1;
    }

    public Participant(Long id, int engineCapacity, String name, String cnp, long raceId, long teamId) {
        super(id);
        this.engineCapacity = engineCapacity;
        this.name = name;
        this.cnp = cnp;
        this.raceId = raceId;
        this.teamId = teamId;
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(int engineCapacity) {
        this.engineCapacity = engineCapacity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCnp() {
        return cnp;
    }

    public void setCnp(String cnp) {
        this.cnp = cnp;
    }

    public long getRaceId() {
        return raceId;
    }

    public void setRaceId(long raceId) {
        this.raceId = raceId;
    }

    public long getTeamId() {
        return teamId;
    }

    public void setTeamId(long teamId) {
        this.teamId = teamId;
    }

    @Override
    public String toString() {
        return "Participant{" +
                "engineCapacity=" + engineCapacity +
                ", name='" + name + '\'' +
                ", cnp='" + cnp + '\'' +
                ", raceId=" + raceId +
                ", teamId=" + teamId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Participant that)) return false;
        return getId().equals(that.getId());
        //return engineCapacity == that.engineCapacity && raceId == that.raceId && teamId == that.teamId && Objects.equals(name, that.name) && Objects.equals(cnp, that.cnp);
    }

}
