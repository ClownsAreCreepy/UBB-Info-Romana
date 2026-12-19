package protocol;

import domain.Sale;
import domain.Show;
import domain.User;
import dtos.SaleUpdateDto;

import java.util.List;

public class Response {
    private ResponseType type;
    private String errorMessage;
    private User user;
    private SaleUpdateDto saleUpdateDto;
    private Sale sale;
    private List<Show> shows;
    private List<Sale> sales;
    private List<Show> showsByDate;

    public Response() {}

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Iterable<Show> getShows() {
        return shows;
    }

    public void setShows(List<Show> shows) {
        this.shows = shows;
    }

    public Iterable<Sale> getSales() {
        return sales;
    }

    public void setSales(List<Sale> sales) {
        this.sales = sales;
    }

    public List<Show> getSalesByDate() {
        return showsByDate;
    }

    public void setShowsByDate(List<Show> showsByDate) {
        this.showsByDate = showsByDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SaleUpdateDto getSaleUpdateDto() {
        return saleUpdateDto;
    }

    public void setSaleUpdateDto(SaleUpdateDto saleUpdateDto) {
        this.saleUpdateDto = saleUpdateDto;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    @Override
    public String toString() {
        return "Response{" +
                "type=" + type +
                ", errorMessage='" + errorMessage + '\'' +
                ", user=" + user + '\n' +
                ", shows=" + shows +
                ", sales=" + sales +
                ", showsByDate=" + showsByDate +
                '}';
    }
}
