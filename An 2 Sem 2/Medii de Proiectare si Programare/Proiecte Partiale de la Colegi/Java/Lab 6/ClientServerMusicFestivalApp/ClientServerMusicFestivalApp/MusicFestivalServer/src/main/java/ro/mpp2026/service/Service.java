package ro.mpp2026.service;

import interfaces.MusicFestivalServices;
import interfaces.Observer;
import interfaces.ObserverMethodType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import domain.Artist;
import domain.Sale;
import domain.Show;
import domain.User;
import domain.validators.SaleValidator;
import exceptions.RepoException;
import exceptions.ServiceException;
import repository.ArtistRepositoryInterface;
import repository.SaleRepositroyInterface;
import repository.ShowRepositoryInterface;
import repository.UserRepositoryInterface;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Service implements MusicFestivalServices {
    private Map<Integer, Observer> loggedInUsers;
    private final UserRepositoryInterface userRepository;
    private final ArtistRepositoryInterface artistRepository;
    private final ShowRepositoryInterface showRepository;
    private final SaleRepositroyInterface saleRepositroy;

    private final SaleValidator saleValidator;

    private static final Logger logger= LogManager.getLogger();


    public Service(UserRepositoryInterface userRepository, ArtistRepositoryInterface artistRepository, ShowRepositoryInterface showRepository, SaleRepositroyInterface saleRepositroy, SaleValidator saleValidator) {
        this.loggedInUsers = new HashMap<>();
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.showRepository = showRepository;
        this.saleRepositroy = saleRepositroy;

        this.saleValidator = saleValidator;
    }

    public synchronized User login(String username, String password, Observer window) {
        User user = findUserByUsername(username);

        if(user != null){
            if(user.getPassword().equals(password)) {
                loggedInUsers.put(user.getId(), window);
                return user;
            }

            throw new ServiceException("Parola este gresita!");
        }
        else {
            throw new ServiceException("Nu exista user-ul cu username-ul dat!");
        }
    }

    public synchronized void logout(User user, Observer window) {
        if(loggedInUsers.containsKey(user.getId())) {
            loggedInUsers.remove(user.getId());
        }
        else {
            throw new ServiceException("User-ul nu este logat!");
        }
    }

    public synchronized User findUserByUsername(String username){
        logger.traceEntry();
        var res = userRepository.findByUsername(username);

        logger.traceExit();
        return res;
    }

    public synchronized Iterable<Show> findAllShows() {
        logger.traceEntry();
        var res = showRepository.findAll();

        logger.traceExit();
        return res;
    }

    public synchronized Iterable<Sale> findAllSales() {
        logger.traceEntry();
        var res = saleRepositroy.findAll();

        logger.traceExit();
        return res;
    }

    public synchronized List<Show> findAllShowsByDate(LocalDate date) {
        logger.traceEntry();
        var res = showRepository.findAllByDate(date);

        logger.traceExit();
        return res;
    }

    public List<Artist> findAllArtistsByDate(LocalDate date) {
        logger.traceEntry();
        var res = artistRepository.findAllByShowDate(date);

        logger.traceExit();
        return res;
    }

    private void notifyForSaleSave(Sale sale) {
        ExecutorService executor= Executors.newFixedThreadPool(3);

        for(var obs: loggedInUsers.values()) {
            if(obs != null) {
                executor.execute(() -> {
                    logger.debug("Notificam window-ul: " + obs);
                    obs.update(ObserverMethodType.SAVE_SALE, sale);
                });
            }
        }

        executor.shutdown();
    }

    public synchronized void saveSale(String clientName, int numberOfSeats, int idShow) {
        logger.traceEntry();

        Show show = showRepository.findOne(idShow);
        if(show == null)
            throw new ServiceException("Nu exista niciun show cu id-ul dat!");

        Sale sale = new Sale(-1, clientName, show, numberOfSeats);
        saleValidator.validate(sale);

        Sale res;
        try{
            res = saleRepositroy.save(sale);
            if(res != null)
                throw new ServiceException("Nu s-a putut salva cu succes tranzactia!");
        }
        catch (RepoException e) {
            throw new ServiceException(e.getMessage());
        }

        notifyForSaleSave(sale);
        logger.traceExit();
    }

    private void notifyForSaleUpdate(int saleId, int newNumberOfSeats) {
        ExecutorService executor= Executors.newFixedThreadPool(3);

        for(var obs: loggedInUsers.values()) {
            if(obs != null) {
                executor.execute(() -> {
                    logger.debug("Notificam window-ul: " + obs + " cu val " + saleId + " " + newNumberOfSeats);
                    obs.update(ObserverMethodType.UPDATE_SALE, List.of(saleId, newNumberOfSeats));
                });
            }
        }

        executor.shutdown();
    }

    public synchronized void updateSaleNumberOfSeats(int saleId, int newNumberOfSeats) {
        logger.traceEntry();

        Sale sale = saleRepositroy.findOne(saleId);
        if(sale == null)
            throw new ServiceException("Nu exista tranzactia data");

        if(newNumberOfSeats <= sale.getNumberOfSeats())
            throw new ServiceException("Numarul nou de locuri trebuie sa fie mai mare decat cel anterior!");

        Sale res;
        Sale toBeValidated = new Sale(saleId, sale.getClientName(), sale.getShow(), newNumberOfSeats);
        saleValidator.validate(toBeValidated);

        try {
            res = saleRepositroy.update(toBeValidated);
        }
        catch (RepoException e) {
            throw new ServiceException(e.getMessage());
        }

        if(res != null ) {
            throw new ServiceException("Nu s-au putut efectua modificarile!");
        }

        notifyForSaleUpdate(saleId, newNumberOfSeats);

        logger.traceExit();
    }
}
