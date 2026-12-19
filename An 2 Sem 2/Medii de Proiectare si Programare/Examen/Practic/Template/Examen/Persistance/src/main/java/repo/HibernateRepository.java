package repo;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import utils.HibernateUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class HibernateRepository<ID, E> implements Repository<ID, E> {

    protected final Logger logger = LogManager.getLogger(this.getClass());

    // Keep track of the entity class type for Hibernate's .find() and HQL queries
    private final Class<E> entityClass;

    public HibernateRepository(Class<E> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public E save(E entity) {
        logger.traceEntry("Saving entity {}", entity);
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = null;
            try {
                tx = session.beginTransaction();
                session.persist(entity);    // add
                tx.commit();
                logger.traceExit("Successfully saved entity");
                return entity;
            } catch (RuntimeException e) {
                if (tx != null) tx.rollback();
                logger.error("Error saving entity:", e);
            }
        }
        return null;
    }

    @Override
    public E update(ID id, E entity) {
        logger.traceEntry("Updating entity with id {}", id);
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = null;
            try {
                tx = session.beginTransaction();
                session.merge(entity);
                tx.commit();
                logger.traceExit("Successfully updated entity");
                return entity;
            } catch (RuntimeException e) {
                if (tx != null) tx.rollback();
                logger.error("Error updating entity:", e);
            }
        }
        return null;
    }

    @Override
    public E findOne(ID id) {
        logger.traceEntry("Finding entity with id {}", id);
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            E entity = session.find(entityClass, id);
            logger.traceExit("Found entity");
            return entity;
        } catch (RuntimeException e) {
            logger.error("Error finding entity:", e);
            return null;
        }
    }

    @Override
    public Iterable<E> findAll() {
        logger.traceEntry("Finding all entities of type {}", entityClass.getSimpleName());
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            List<E> entities = session.createQuery("from " + entityClass.getSimpleName(), entityClass).list();
            logger.traceExit("Found {} entities", entities.size());
            return entities;
        } catch (RuntimeException e) {
            logger.error("Error fetching all entities:", e);
            return new ArrayList<>();
        }
    }
}