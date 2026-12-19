package dtos;

public class SaleUpdateDto {
    private int id;
    private int newNumberOfSeats;

    public SaleUpdateDto(int id, int newNumberOfSeats) {
        this.id = id;
        this.newNumberOfSeats = newNumberOfSeats;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNewNumberOfSeats() {
        return newNumberOfSeats;
    }

    public void setNewNumberOfSeats(int newNumberOfSeats) {
        this.newNumberOfSeats = newNumberOfSeats;
    }

    @Override
    public String toString() {
        return "SaleUpdateDto{" +
                "id=" + id +
                ", newNumberOfSeats=" + newNumberOfSeats +
                '}';
    }
}
