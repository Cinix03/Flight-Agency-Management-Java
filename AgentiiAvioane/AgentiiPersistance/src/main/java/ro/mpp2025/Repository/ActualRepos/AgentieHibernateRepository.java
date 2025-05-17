package ro.mpp2025.Repository.ActualRepos;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import ro.mpp2025.Models.Agentie;
import ro.mpp2025.Repository.HibernateUtils;
import ro.mpp2025.Repository.Interfaces.AgentieRepository;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Repository
public class AgentieHibernateRepository implements AgentieRepository {
    @Override
    public Optional<Agentie> save(Agentie entity) {
        try {
            HibernateUtils.inTransaction((Function<Session, Void>) session -> { session.persist(entity); return null; });
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.of(entity);
        }
    }

    @Override
    public Optional<Agentie> delete(Long id) {
        try {
            HibernateUtils.inTransaction((Function<Session, Void>) session -> {
                Agentie existing = session.get(Agentie.class, id);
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
    public Optional<Agentie> findOne(Long id) {
        Agentie result = HibernateUtils.inTransaction((Function<Session, Agentie>) session -> session.get(Agentie.class, id));
        return Optional.ofNullable(result);
    }

    @Override
    public List<Agentie> getAll() {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Agentie", Agentie.class).getResultList();
        }
    }

    @Override
    public Optional<Agentie> update(Agentie entity) {
        try {
            HibernateUtils.inTransaction((Function<Session, Agentie>) session -> { session.merge(entity); return entity; });
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.of(entity);
        }
    }

    @Override
    public Optional<Agentie> findByName(String name) {
        return Optional.empty();
    }
}

