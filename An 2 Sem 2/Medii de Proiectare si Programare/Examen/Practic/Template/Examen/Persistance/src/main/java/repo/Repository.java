package repo;

public interface Repository<ID, E> {
    E save(E entity);
    E update(ID id,E entity);

    E findOne(ID id);
    Iterable<E> findAll();
}
