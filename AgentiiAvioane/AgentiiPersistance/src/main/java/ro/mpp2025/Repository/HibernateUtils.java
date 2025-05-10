package ro.mpp2025.Repository;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Utility class for setting up Hibernate SessionFactory and simplifying transactions.
 */
public class HibernateUtils {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();

            // Încarci proprietățile din hibernate.properties
            configuration.configure();          // dacă ai totuși un cfg xml
            // sau: configuration
            //     .addProperties( /* din Resources hibernate.properties */ );

            // *** AICI înregistrezi entitățile ***
            configuration
                    .addAnnotatedClass(ro.mpp2025.Models.Agentie.class)
                    .addAnnotatedClass(ro.mpp2025.Models.Angajat.class)
                    .addAnnotatedClass(ro.mpp2025.Models.Zbor.class);

            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build();

            return configuration.buildSessionFactory(registry);
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Returnează SessionFactory-ul singleton.
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Execută o acțiune într-o tranzacție Hibernate (void).
     */
    public static void inTransaction(Consumer<Session> action) {
        inTransaction(session -> {
            action.accept(session);
            return null;
        });
    }

    /**
     * Execută o funcție într-o tranzacție Hibernate și returnează rezultatul.
     */
    public static <R> R inTransaction(Function<Session, R> function) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            R result = function.apply(session);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Închide SessionFactory și eliberează resurse.
     */
    public static void shutdown() {
        getSessionFactory().close();
    }
}