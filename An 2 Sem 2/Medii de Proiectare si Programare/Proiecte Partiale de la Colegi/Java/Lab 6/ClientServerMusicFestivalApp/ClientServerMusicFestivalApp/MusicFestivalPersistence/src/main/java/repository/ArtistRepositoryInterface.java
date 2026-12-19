package repository;

import domain.Artist;

import java.time.LocalDate;
import java.util.List;

public interface ArtistRepositoryInterface extends Repository<Integer, Artist>{
    public List<Artist> findAllByShowDate(LocalDate date);
}
