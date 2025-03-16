package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ro.mpp2025.Domain.Entity;
import ro.mpp2025.Domain.Tichet;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.TichetRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TichetDbRepository<ID, E extends Entity<ID>> implements TichetRepository<ID, E> {
    private static final Logger logger = LogManager.getLogger();

    private final Connection connection;
    private final AngajatRepository<Long, Angajat> angajatRepo;
    private final ZborRepository<Long, Zbor> zborRepo;

    public TichetDbRepository(AngajatRepository<Long, Angajat> angajatRepo, ZborRepository<Long, Zbor> zborRepo) {
        this.connection = CommonUtils.getConnection(); // Singleton connection
        this.angajatRepo = angajatRepo;
        this.zborRepo = zborRepo;
    }

    @Override
    public Optional<E> save(E entity) {
        Tichet tichet = (Tichet) entity;
        String sql = "INSERT INTO Tichete (idAngajat, idZbor, numar) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, tichet.getAngajat().getId());
            pstmt.setLong(2, tichet.getZbor().getId());
            pstmt.setInt(3, tichet.getNumar());
            pstmt.executeUpdate();
            return Optional.empty();
        } catch (SQLException e) {
            logger.error("Eroare la salvare Tichete: {}", tichet, e);
        }
        return Optional.of(entity);
    }

    @Override
    public Optional<E> delete(ID id) {
        String sql = "DELETE FROM Tichete WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return Optional.empty();
            }
        } catch (SQLException e) {
            logger.error("Eroare la stergere Tichete: {}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<E> findOne(ID id) {
        String sql = "SELECT * FROM Tichete WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Long idAngajat = rs.getLong("idAngajat");
                Long idZbor = rs.getLong("idZbor");

                Optional<Angajat> angajat = angajatRepo.findOne(idAngajat);
                Optional<Zbor> zbor = zborRepo.findOne(idZbor);

                if (angajat.isPresent() && zbor.isPresent()) {
                    Tichet tichet = new Tichet(angajat.get(), zbor.get(), rs.getInt("numar"));
                    return Optional.of((E) tichet);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la cautare Tichete: {}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<E> getAll() {
        List<E> tichete = new ArrayList<>();
        String sql = "SELECT * FROM Tichete";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Long idAngajat = rs.getLong("idAngajat");
                Long idZbor = rs.getLong("idZbor");

                Optional<Angajat> angajat = angajatRepo.findOne(idAngajat);
                Optional<Zbor> zbor = zborRepo.findOne(idZbor);

                if (angajat.isPresent() && zbor.isPresent()) {
                    Tichet tichet = new Tichet(angajat.get(), zbor.get(), rs.getInt("numar"));
                    tichete.add((E) tichet);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la getAll Tichete: {}", e, e);
        }
        return tichete;
    }

    @Override
    public Optional<E> update(E entity) {
        return Optional.empty(); // Nu avem nevoie să modificăm tichetele
    }
}
