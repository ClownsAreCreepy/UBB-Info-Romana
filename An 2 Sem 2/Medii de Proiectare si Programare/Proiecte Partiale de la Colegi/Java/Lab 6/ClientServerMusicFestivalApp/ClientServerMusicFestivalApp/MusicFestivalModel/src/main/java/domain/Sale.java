package domain;

public class Sale extends Entity<Integer>{
    private String clientName;
    private Show show;
    private int numberOfSeats;

    public Sale(Integer id, String clientName, Show show, int numberOfSeats) {
        super(id);
        this.clientName = clientName;
        this.show = show;
        this.numberOfSeats = numberOfSeats;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Show getShow() {
        return show;
    }

    public void setShow(Show show) {
        this.show = show;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    public void setNumberOfSeats(int numberOfSeats) {
        this.numberOfSeats = numberOfSeats;
    }

    @Override
    public String toString() {
        return "Sale{" +
                "clientName='" + clientName + '\'' +
                ", show=" + show +
                ", numberOfSeats=" + numberOfSeats +
                ", id=" + id +
                '}';
    }
}
