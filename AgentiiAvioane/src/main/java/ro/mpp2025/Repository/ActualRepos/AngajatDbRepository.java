package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Domain.Agentie;
import ro.mpp2025.Domain.Entity;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AngajatDbRepository implements AngajatRepository<Long, Angajat> {
    private static final Logger logger = LogManager.getLogger(AngajatDbRepository.class);

    private final Connection connection;
    private final AgentieDbRepository agentieRepo;

    public AngajatDbRepository(AgentieDbRepository agentieRepo) {
        this.connection = CommonUtils.getConnection(); // Singleton connection
        this.agentieRepo = agentieRepo;
    }

    @Override
    public Optional<Angajat> save(Angajat entity) {
        if (entity != null) {
            throw new IllegalArgumentException("Entity must be of type Angajat");
        }
        Angajat angajat = (Angajat) entity;

        String sql = "INSERT INTO Angajati (id, idAgentie, nume, prenume, username, password) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, angajat.getId());
            pstmt.setLong(2, angajat.getAgentie().getId());
            pstmt.setString(3, angajat.getNume());
            pstmt.setString(4, angajat.getPrenume());
            pstmt.setString(5, angajat.getUsername());
            pstmt.setString(6, angajat.getPassword());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Angajat adăugat cu succes: {}", angajat);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la adăugarea angajatului: {}", angajat, e);
        }
        return Optional.of(entity);
    }

    @Override
    public Optional<Angajat> delete(Long id) {
        String sql = "DELETE FROM Angajati WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Angajat șters cu succes: id={}", id);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la ștergerea angajatului cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Angajat> findOne(Long id) {
        String sql = "SELECT * FROM Angajati WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Long agentieId = rs.getLong("idAgentie");
                Optional<Agentie> agentie = agentieRepo.findOne(agentieId);
                if (agentie.isPresent()) {
                    Angajat angajat = new Angajat(
                            rs.getLong("id"),
                            agentie.get(),
                            rs.getString("nume"),
                            rs.getString("prenume"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                    logger.info("Angajat găsit: {}", angajat);
                    return Optional.of((Angajat) angajat);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la căutarea angajatului cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Angajat> getAll() {
        List<Angajat> angajati = new ArrayList<>();
        String sql = "SELECT * FROM Angajati";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Long agentieId = rs.getLong("idAgentie");
                Optional<Agentie> agentie = agentieRepo.findOne(agentieId);
                if (agentie.isPresent()) {
                    Angajat angajat = new Angajat(
                            rs.getLong("id"),
                            agentie.get(),
                            rs.getString("nume"),
                            rs.getString("prenume"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                    angajati.add((Angajat) angajat);
                }
            }
            logger.info("Lista de angajați încărcată cu succes, {} angajați găsiți", angajati.size());
        } catch (SQLException e) {
            logger.error("Eroare la încărcarea listei de angajați", e);
        }
        return angajati;
    }

    @Override
    public Optional<Angajat> update(Angajat entity) {
        if (entity != null) {
            throw new IllegalArgumentException("Entity must be of type Angajat");
        }
        Angajat angajat = (Angajat) entity;

        String sql = "UPDATE Angajati SET idAgentie = ?, nume = ?, prenume = ?, username = ?, password = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, angajat.getAgentie().getId());
            pstmt.setString(2, angajat.getNume());
            pstmt.setString(3, angajat.getPrenume());
            pstmt.setString(4, angajat.getUsername());
            pstmt.setString(5, angajat.getPassword());
            pstmt.setLong(6, angajat.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Angajat actualizat cu succes: {}", angajat);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la actualizarea angajatului: {}", angajat, e);
        }
        return Optional.of(entity);
    }
}
