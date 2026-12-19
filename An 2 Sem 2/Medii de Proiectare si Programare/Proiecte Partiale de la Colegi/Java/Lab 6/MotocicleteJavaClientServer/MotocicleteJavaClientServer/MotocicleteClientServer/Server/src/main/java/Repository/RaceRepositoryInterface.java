package Repository;

import Domain.Race;

import java.util.List;

public interface RaceRepositoryInterface extends Repository<Long, Race> {

    List<Integer> engineCapacities();
    List<Race> findByEngineCapacity(Integer engineCapacity);
}
