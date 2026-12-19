package services;

import domain.User;

public interface IServices {
    User login(String username, IObserver client) throws Exception;

    void logout(String username, IObserver client) throws Exception;
}