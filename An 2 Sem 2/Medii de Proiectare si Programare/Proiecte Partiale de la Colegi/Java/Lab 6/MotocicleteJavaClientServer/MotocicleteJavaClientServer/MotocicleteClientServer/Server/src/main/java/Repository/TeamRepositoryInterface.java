package Repository;

import Domain.Team;

public interface TeamRepositoryInterface extends Repository<Long, Team>{

    Team findByName(String name);
}
