package dtos;

public class SaleSaveDto {
    private String clientName;
    private int numberOfSeats;
    private int showId;

    public String getClientName() {
        return clientName;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    public int getShowId() {
        return showId;
    }

    public SaleSaveDto(String clientName, int numberOfSeats, int showId) {
        this.clientName = clientName;
        this.numberOfSeats = numberOfSeats;
        this.showId = showId;
    }
}
