package observer;


import observer.event.Event;

public interface Observer<E extends Event> {
    void update(E e);
}