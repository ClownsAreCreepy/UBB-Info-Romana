package interfaces;

import domain.Sale;
import domain.Show;
import domain.User;

import java.time.LocalDate;
import java.util.List;

public interface MusicFestivalServices {
    public User login(String username, String password, Observer window);

    public void logout(User user, Observer window);

    public User findUserByUsername(String username);

    public Iterable<Show> findAllShows();

    public Iterable<Sale> findAllSales();

    public List<Show> findAllShowsByDate(LocalDate date);

    public void saveSale(String clientName, int numberOfSeats, int idShow);

    public void updateSaleNumberOfSeats(int saleId, int newNumberOfSeats);
}
