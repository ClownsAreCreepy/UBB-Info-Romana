package server.service;

import domain.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import repo.user.UserRepository;
import services.IObserver;
import services.IServices;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Service implements IServices {
    private final UserRepository userRepo;
    // private final GameRepository gameRepo;

    private Map<String, IObserver> loggedUsers;

    private static final Logger logger = LogManager.getLogger();

    public Service(UserRepository users) {
        this.userRepo = users;
        this.loggedUsers = new ConcurrentHashMap<>();
    }

    @Override
    public synchronized User login(String username, IObserver window) throws Exception {
        User user = userRepo.findByUsername(username);
        if (user != null) {
            if (loggedUsers.get(username) != null)
                throw new Exception("User already logged in!");

            loggedUsers.put(username, window);
            return user;
        }
        throw new Exception("There is no user with this username!");
    }

    @Override
    public synchronized void logout(String username, IObserver window) throws Exception {
        IObserver localClient = loggedUsers.remove(username);

        if (localClient == null)
            throw new Exception("User " + username + " is not logged in!");
    }

    private void notifyUsers() {
        for (IObserver observer : loggedUsers.values()) {
            new Thread(() -> {
                try {
                    observer.notifyUpdate();
                } catch (Exception e) {
                    logger.error("Error while notifying users! {}", e.getMessage());
                }
            }).start();
        }
    }
}