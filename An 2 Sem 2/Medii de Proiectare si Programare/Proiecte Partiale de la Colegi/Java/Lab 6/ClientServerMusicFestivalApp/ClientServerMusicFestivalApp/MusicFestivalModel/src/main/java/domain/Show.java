package domain;

import java.time.LocalDateTime;

public class Show extends Entity<Integer>{
    private LocalDateTime date;
    private String location;
    private int numberOfAvailableSeats;
    private int numberOfTakenSeats;
    private Artist artist;

    public Show(int id, LocalDateTime date, String location, int numberOfAvailableSeats, int numberOfTakenSeats, Artist artist) {
        super(id);
        this.date = date;
        this.location = location;
        this.numberOfAvailableSeats = numberOfAvailableSeats;
        this.numberOfTakenSeats = numberOfTakenSeats;
        this.artist = artist;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getNumberOfAvailableSeats() {
        return numberOfAvailableSeats;
    }

    public void setNumberOfAvailableSeats(int numberOfAvailableSeats) {
        this.numberOfAvailableSeats = numberOfAvailableSeats;
    }

    public int getNumberOfTakenSeats() {
        return numberOfTakenSeats;
    }

    public void setNumberOfTakenSeats(int numberOfTakenSeats) {
        this.numberOfTakenSeats = numberOfTakenSeats;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    @Override
    public String toString() {
        return "Show{" +
                "date=" + date +
                ", location='" + location + '\'' +
                ", numberOfAvailableSeats=" + numberOfAvailableSeats +
                ", numberOfTakenSeats=" + numberOfTakenSeats +
                ", artist=" + artist +
                ", id=" + id +
                '}';
    }
}
