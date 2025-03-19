package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.ZborRepository;


import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZborDbRepository implements ZborRepository {
    private static final Logger logger = LogManager.getLogger(ZborDbRepository.class);
    private final Connection connection;

    public ZborDbRepository() {
        this.connection = CommonUtils.getConnection(); // Singleton connection
    }

    @Override
    public Optional<Zbor> save(Zbor entity) {
        String sql = "INSERT INTO Zboruri (destinatia, data_si_ora_plecarii, aeroport, numar_locuri_disponibile, pret) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getDestinatia());
            pstmt.setTimestamp(2, Timestamp.valueOf(entity.getDataSiOraPlecarii()));
            pstmt.setString(3, entity.getAeroport());
            pstmt.setInt(4, entity.getNumarLocuriDisponibile());
            pstmt.setDouble(5, entity.getPret());

            pstmt.executeUpdate();
            logger.info("Zbor salvat cu succes: {}", entity);
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Eroare la salvarea zborului: {}", entity, e);
        }
        return Optional.of(entity);
    }

    @Override
    public Optional<Zbor> delete(Long id) {
        String sql = "DELETE FROM Zboruri WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, id);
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
            pstmt.setLong(1, id);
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
                zboruri.add(zbor);
            }
            logger.info("Lista de zboruri incarcata cu succes, {} zboruri gasite", zboruri.size());
        } catch (SQLException e) {
            logger.error("Eroare la incarcarea listei de zboruri", e);
        }
        return zboruri;
    }

    @Override
    public Optional<Zbor> update(Zbor entity) {
        String sql = "UPDATE Zboruri SET destinatia = ?, data_si_ora_plecarii = ?, aeroport = ?, numar_locuri_disponibile = ?, pret = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, entity.getDestinatia());
            pstmt.setTimestamp(2, Timestamp.valueOf(entity.getDataSiOraPlecarii()));
            pstmt.setString(3, entity.getAeroport());
            pstmt.setInt(4, entity.getNumarLocuriDisponibile());
            pstmt.setDouble(5, entity.getPret());
            pstmt.setLong(6, entity.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Zbor actualizat cu succes: {}", entity);
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la actualizarea zborului: {}", entity, e);
        }
        return Optional.of(entity);
    }

    @Override
    public List<Zbor> findFlightsByDestinationAndDate(String destination, LocalDate date) {
        String sql = "SELECT z.id, z.destinatia, z.data_si_ora_plecarii, z.aeroport, z.numar_locuri_disponibile, z.pret, SUM(t.numar) AS numar FROM Zboruri z " +
                "LEFT JOIN Tichete t ON t.idZbor=z.id "+
                "GROUP BY z.id "+
                "HAVING (numar < z.numar_locuri_disponibile OR COUNT(numar)=0) AND destinatia = ? AND data_si_ora_plecarii BETWEEN ? AND ?";
        List<Zbor> zboruri = new ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, destination);
            pstmt.setString(2, date.toString() + " 00:00:00");
            pstmt.setString(3, date.toString() + " 23:59:59");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Zbor zbor = new Zbor(
                            rs.getLong("id"),
                            rs.getString("destinatia"),
                            rs.getTimestamp("data_si_ora_plecarii").toLocalDateTime(),
                            rs.getString("aeroport"),
                            rs.getInt("numar_locuri_disponibile") - rs.getInt("numar"),
                            rs.getDouble("pret")
                    );
                    zboruri.add(zbor);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la filtrare zboruri", e);
            throw new RuntimeException("Eroare la căutarea zborurilor", e);
        }
        return zboruri;
    }


    @Override
    public List<String> findAllDestinations() {
        String sql = "SELECT DISTINCT destinatia FROM Zboruri";
        List<String> destinatii = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                destinatii.add(rs.getString("destinatia"));
            }
        } catch (SQLException e) {
            logger.error("Eroare la filtrare zboruri", e);
        }
        return destinatii;
    }

    @Override
    public List<String> findAllAirports() {
        String sql = "SELECT DISTINCT aeroport FROM Zboruri";
        List<String> aeroporturi = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                aeroporturi.add(rs.getString("aeroport"));
            }
        } catch (SQLException e) {
            logger.error("Eroare la filtrare zboruri", e);
        }
        return aeroporturi;
    }

    @Override
    public List<Zbor> findAllFlightsAvailable() {
        List<Zbor> zboruri = new ArrayList<>();
        String sql = "SELECT z.id, z.destinatia, z.data_si_ora_plecarii, z.aeroport, z.numar_locuri_disponibile, z.pret, SUM(t.numar) AS numar FROM Zboruri z " +
                "LEFT JOIN Tichete t ON t.idZbor=z.id "+
                "GROUP BY z.id "+
                "HAVING numar < z.numar_locuri_disponibile OR COUNT(numar)=0";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Zbor zbor = new Zbor(
                        rs.getLong("id"),
                        rs.getString("destinatia"),
                        rs.getTimestamp("data_si_ora_plecarii").toLocalDateTime(),
                        rs.getString("aeroport"),
                        rs.getInt("numar_locuri_disponibile")-rs.getInt("numar"),
                        rs.getDouble("pret")
                );
                zboruri.add(zbor);
            }
            logger.info("Lista de zboruri incarcata cu succes, {} zboruri gasite", zboruri.size());
        } catch (SQLException e) {
            logger.error("Eroare la incarcarea listei de zboruri", e);
        }
        return zboruri;
    }
}