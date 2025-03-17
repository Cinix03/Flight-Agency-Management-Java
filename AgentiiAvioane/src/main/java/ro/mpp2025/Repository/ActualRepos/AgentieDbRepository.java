package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Agentie;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.AgentieRepository;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AgentieDbRepository implements AgentieRepository {
    private static final Logger logger = LogManager.getLogger(AgentieDbRepository.class);
    private final Connection connection;

    public AgentieDbRepository() {
        this.connection = CommonUtils.getConnection(); // Singleton connection
    }

    @Override
    public Optional<Agentie> save(Agentie entity) {
        if (entity==null) {
            throw new IllegalArgumentException("Entity must be of type Agentie");
        }

        String sql = "INSERT INTO Agentii (nume) VALUES  (?)";
        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {

            pstmt.setString(1, entity.getNume());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Agentie salvată cu succes: {}", entity);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la salvarea agentiei: {}", entity, e);
        }
        return Optional.of(entity);
    }

    @Override
    public Optional<Agentie> delete(Long id) {
        String sql = "DELETE FROM Agentii WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Agentie ștearsă cu succes: id={}", id);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la ștergerea agentiei cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Agentie> findOne(Long id) {
        String sql = "SELECT * FROM Agentii WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Agentie agentie = new Agentie(rs.getLong("id"), rs.getString("nume"));
                logger.info("Agentie găsită: {}", agentie);
                return Optional.of(agentie);
            }
        } catch (SQLException e) {
            logger.error("Eroare la căutarea agentiei cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Agentie> getAll() {
        List<Agentie> agentii = new ArrayList<>();
        String sql = "SELECT * FROM Agentii";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Agentie agentie = new Agentie(rs.getLong("id"), rs.getString("nume"));
                agentii.add(agentie);
            }
            logger.info("Lista de agentii încărcată cu succes, {} agentii găsite", agentii.size());
        } catch (SQLException e) {
            logger.error("Eroare la încărcarea listei de agentii", e);
        }
        return agentii;
    }

    @Override
    public Optional<Agentie> update(Agentie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must be of type Agentie");
        }

        String sql = "UPDATE Agentii SET nume = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, entity.getNume());
            pstmt.setLong(2, entity.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Agentie actualizată cu succes: {}", entity);
                return Optional.of(entity);
            }
        } catch (SQLException e) {
            logger.error("Eroare la actualizarea agentiei: {}", entity, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Agentie> findByName(String name) {
        Optional<Agentie> agentieOp = Optional.empty();
        String sql = "SELECT * FROM Agentii WHERE nume = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Agentie agentie = new Agentie(rs.getLong("id"), rs.getString("nume"));
                agentieOp = Optional.of(agentie);
                logger.info("Agentie găsită: {}", agentie);
                return Optional.of(agentie);
            }
        } catch (SQLException e) {
            logger.error("Eroare la căutarea agentiei cu nume={}", name, e);
        }
        return Optional.empty();
    }
}
