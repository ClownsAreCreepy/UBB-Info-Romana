package utils;

import domain.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtils {
    private static SessionFactory sessionFactory;

    private static SessionFactory createNewSessionFactory() {
        try {
            sessionFactory = new Configuration()
                    .addAnnotatedClass(User.class) // here
                    .buildSessionFactory();
            return sessionFactory;
        } catch (Exception e) {
            System.err.println("Error creating SessionFactory: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed())
        {
            sessionFactory = createNewSessionFactory();
        }
        return sessionFactory;
    }

    public static void closeSessionFactory() {
        if (sessionFactory != null)
            sessionFactory.close();
    }
}
