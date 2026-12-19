package services;

public interface IObserver {
    void notifyUpdate() throws Exception;   // add the object with which we modify afterwards
}