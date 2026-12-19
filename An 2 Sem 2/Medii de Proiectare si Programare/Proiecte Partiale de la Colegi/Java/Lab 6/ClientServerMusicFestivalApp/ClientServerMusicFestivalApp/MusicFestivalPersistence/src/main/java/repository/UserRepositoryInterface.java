package repository;

import domain.User;

public interface UserRepositoryInterface extends Repository<Integer, User>{
    public User findByUsername(String username);
}
