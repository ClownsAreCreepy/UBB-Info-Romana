package protocol;

import domain.Sale;
import domain.User;
import dtos.SaleSaveDto;
import dtos.SaleUpdateDto;

import java.time.LocalDate;

public class Request {
    private RequestType type;
    private User user;
    private SaleSaveDto saleSaveDto;
    private SaleUpdateDto saleUpdateDto;
    private LocalDate date;

    public Request() {
    }

    public RequestType getType() {
        return type;
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    public SaleSaveDto getSaleSaveDto() {
        return saleSaveDto;
    }

    public void setSaleSaveDto(SaleSaveDto saleSaveDto) {
        this.saleSaveDto = saleSaveDto;
    }

    public User getUser() {
        return user;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    @Override
    public String toString() {
        return "Request{" +
                "type=" + type +
                ", user=" + user +
                ", saleSaveDto=" + saleSaveDto +
                ", saleUpdateDto=" + saleUpdateDto +
                ", date=" + date +
                '}';
    }
}
