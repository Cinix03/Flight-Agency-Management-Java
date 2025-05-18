package ro.mpp2025.Repository.ActualRepos;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import ro.mpp2025.Models.Agentie;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Repository.HibernateUtils;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Repository
public class AngajatHibernateRepository implements AngajatRepository {
    @Override
    public Optional<Angajat> save(Angajat entity) {
        try {
            entity.setAgentie(new Agentie(1L, "nume"));
            HibernateUtils.inTransaction((Function<Session, Void>) session -> { session.persist(entity); return null; });
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.of(entity);
        }
    }

    @Override
    public Optional<Angajat> delete(Long id) {
        try {
            HibernateUtils.inTransaction((Function<Session, Void>) session -> {
                Angajat existing = session.get(Angajat.class, id);
                if (existing != null) session.remove(existing);
                return null;
            });
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<Angajat> findOne(Long id) {
        Angajat result = HibernateUtils.inTransaction((Function<Session, Angajat>) session -> session.get(Angajat.class, id));
        return Optional.ofNullable(result);
    }

    @Override
    public List<Angajat> getAll() {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Angajat", Angajat.class).getResultList();
        }
    }

    @Override
    public Optional<Angajat> update(Angajat entity) {
        try {
            HibernateUtils.inTransaction((Function<Session, Angajat>) session -> { session.merge(entity); return entity; });
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.of(entity);
        }
    }

    @Override
    public Optional<Angajat> getAngajatByUsername(String username) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            Angajat res = session.createQuery(
                            "from Angajat where username = :u", Angajat.class)
                    .setParameter("u", username)
                    .uniqueResult();
            return Optional.ofNullable(res);
        }
    }
}