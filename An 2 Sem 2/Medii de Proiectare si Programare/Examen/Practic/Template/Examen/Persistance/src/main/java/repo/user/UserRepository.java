package repo.user;

import domain.User;
import repo.Repository;

public interface UserRepository extends Repository<Long, User> {
    User findByUsername(String username);
}
