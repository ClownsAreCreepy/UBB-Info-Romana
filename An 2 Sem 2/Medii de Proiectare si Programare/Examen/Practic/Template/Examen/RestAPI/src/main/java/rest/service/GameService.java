package rest.service;

import domain.Game;
import org.springframework.stereotype.Service;
// import repo.GameRepository;

@Service
public class GameService {
    // @Autowired
    // private GameRepository gameRepository;

    public Iterable<Game> findAllGames() {
        // return gameRepository.findAll();
        return null;
    }

    // public Iterable<Game> findGamesByPlayer(String player) { ... }
}