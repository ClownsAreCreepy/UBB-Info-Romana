package repository;

import domain.Show;

import java.time.LocalDate;
import java.util.List;

public interface ShowRepositoryInterface extends Repository<Integer, Show>{
    public List<Show> findAllByDate(LocalDate date);
}
