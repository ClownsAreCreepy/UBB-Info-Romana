package repo.user;

import domain.User;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;
import repo.HibernateRepository;
import utils.HibernateUtils;

@Repository
public class UserHibernateRepository extends HibernateRepository<Long, User> implements UserRepository {

    public UserHibernateRepository() {
        super(User.class);
        logger.info("Initializing UserHibernateRepository with generic hibernate base...");
    }

    @Override
    public User findByUsername(String username) {
        logger.traceEntry("Finding user by username {}", username);
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("from User where username = :un", User.class);
            query.setParameter("un", username);

            User user = query.uniqueResult();
            logger.traceExit("Found user");
            return user;
        } catch (RuntimeException e) {
            logger.error("Error finding user by username: ", e);
            return null;
        }
    }
}