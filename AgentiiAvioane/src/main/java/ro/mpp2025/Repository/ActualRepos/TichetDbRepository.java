package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ro.mpp2025.Domain.*;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.TichetRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TichetDbRepository implements TichetRepository<Tuple<Long, Long>, Tichet> {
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
    public Optional<Tichet> save(Tichet entity) {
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
    public Optional<Tichet> delete(Tuple<Long, Long> id) {
        String sql = "DELETE FROM Tichete WHERE idAngajat = ? and idZbor = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id.getFirst());
            pstmt.setLong(2, (Long) id.getSecond());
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
    public Optional<Tichet> findOne(Tuple<Long, Long> id) {
        String sql = "SELECT * FROM Tichete WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, (Long) id.getFirst());
            pstmt.setLong(2, id.getSecond());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Long idAngajat = rs.getLong("idAngajat");
                Long idZbor = rs.getLong("idZbor");

                Optional<Angajat> angajat = angajatRepo.findOne(idAngajat);
                Optional<Zbor> zbor = zborRepo.findOne(idZbor);

                if (angajat.isPresent() && zbor.isPresent()) {
                    Tichet tichet = new Tichet(angajat.get(), zbor.get(), rs.getInt("numar"));
                    return Optional.of((Tichet) tichet);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la cautare Tichete: {}", id, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Tichet> getAll() {
        List<Tichet> tichete = new ArrayList<>();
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
                    tichete.add(tichet);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la getAll Tichete: {}", e, e);
        }
        return tichete;
    }

    @Override
    public Optional<Tichet> update(Tichet entity) {
        return Optional.empty(); // Nu avem nevoie să modificăm tichetele
    }
}
