package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Entity;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.Repository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;


import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZborDbRepository implements ZborRepository<Long, Zbor> {
    private static final Logger logger = LogManager.getLogger(ZborDbRepository.class);
    private final Connection connection;

    public ZborDbRepository() {
        this.connection = CommonUtils.getConnection(); // Singleton connection
    }

    @Override
    public Optional<Zbor> save(Zbor entity) {
        Zbor zbor = (Zbor) entity;
        String sql = "INSERT INTO Zboruri (id, destinatia, data_si_ora_plecarii, aeroport, numar_locuri_disponibile, pret) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, zbor.getId());
            pstmt.setString(2, zbor.getDestinatia());
            pstmt.setTimestamp(3, Timestamp.valueOf(zbor.getDataSiOraPlecarii()));
            pstmt.setString(4, zbor.getAeroport());
            pstmt.setInt(5, zbor.getNumarLocuriDisponibile());
            pstmt.setDouble(6, zbor.getPret());

            pstmt.executeUpdate();
            logger.info("Zbor salvat cu succes: {}", zbor);
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Eroare la salvarea zborului: {}", zbor, e);
        }
        return Optional.of(entity);
    }

    @Override
    public Optional<Zbor> delete(Long id) {
        String sql = "DELETE FROM Zboruri WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Zbor sters cu succes: id={}", id);
                return Optional.empty();
            }

        } catch (SQLException e) {
            logger.error("Eroare la stergerea zborului cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Zbor> findOne(Long id) {
        String sql = "SELECT * FROM Zboruri WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Zbor zbor = new Zbor(
                        rs.getLong("id"),
                        rs.getString("destinatia"),
                        rs.getTimestamp("data_si_ora_plecarii").toLocalDateTime(),
                        rs.getString("aeroport"),
                        rs.getInt("numar_locuri_disponibile"),
                        rs.getDouble("pret")
                );
                logger.info("Zbor gasit: {}", zbor);
                return Optional.of(zbor);
            }
        } catch (SQLException e) {
            logger.error("Eroare la cautarea zborului cu id={}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Zbor> getAll() {
        List<Zbor> zboruri = new ArrayList<>();
        String sql = "SELECT * FROM Zboruri";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Zbor zbor = new Zbor(
                        rs.getLong("id"),
                        rs.getString("destinatia"),
                        rs.getTimestamp("data_si_ora_plecarii").toLocalDateTime(),
                        rs.getString("aeroport"),
                        rs.getInt("numar_locuri_disponibile"),
                        rs.getDouble("pret")
                );
                zboruri.add((Zbor) zbor);
            }
            logger.info("Lista de zboruri incarcata cu succes, {} zboruri gasite", zboruri.size());
        } catch (SQLException e) {
            logger.error("Eroare la incarcarea listei de zboruri", e);
        }
        return zboruri;
    }

    @Override
    public Optional<Zbor> update(Zbor entity) {
        Zbor zbor = (Zbor) entity;
        String sql = "UPDATE Zboruri SET destinatia = ?, data_si_ora_plecarii = ?, aeroport = ?, numar_locuri_disponibile = ?, pret = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, zbor.getDestinatia());
            pstmt.setTimestamp(2, Timestamp.valueOf(zbor.getDataSiOraPlecarii()));
            pstmt.setString(3, zbor.getAeroport());
            pstmt.setInt(4, zbor.getNumarLocuriDisponibile());
            pstmt.setDouble(5, zbor.getPret());
            pstmt.setLong(6, zbor.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Zbor actualizat cu succes: {}", zbor);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la actualizarea zborului: {}", zbor, e);
        }
        return Optional.of(entity);
    }

    @Override
    public List<Zbor> findFlightsByDestinationAndDate(String destination, LocalDateTime date) {
        String sql = "SELECT * FROM Zboruri WHERE destinatia=? AND data_si_ora_plecarii=?";
        List<Zbor> zboruri = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, destination);
            pstmt.setTimestamp(2, Timestamp.valueOf(destination));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Zbor zbor = new Zbor(
                        rs.getLong("id"),
                        rs.getString("destinatia"),
                        rs.getTimestamp("data_si_ora_plecarii").toLocalDateTime(),
                        rs.getString("aeroport"),
                        rs.getInt("numar_locuri_disponibile"),
                        rs.getDouble("pret")
                );
                zboruri.add((Zbor) zbor);
            }
            return zboruri;
        } catch (SQLException e) {
            logger.error("Eroare la filtrare zboruri", e);
        }
        return zboruri;
    }
}