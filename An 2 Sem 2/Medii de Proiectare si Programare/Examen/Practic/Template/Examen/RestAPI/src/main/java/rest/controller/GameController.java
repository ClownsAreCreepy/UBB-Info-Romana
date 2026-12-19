package rest.controller;

import domain.Game;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rest.service.GameService;

import java.util.stream.StreamSupport;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/games")
public class GameController {

    @Autowired
    private GameService gameService;

    @GetMapping
    public Game[] getGames(@RequestParam(value = "filterParam", required = false) String filterParam) {
        /*
        if (filterParam != null) {
            return StreamSupport.stream(gameService.findGamesByPlayer(filterParam).spliterator(), false)
                    .toList().toArray(new Game[0]);
        }
        */

        return StreamSupport.stream(gameService.findAllGames().spliterator(), false)
                .toList().toArray(new Game[0]);
    }
}