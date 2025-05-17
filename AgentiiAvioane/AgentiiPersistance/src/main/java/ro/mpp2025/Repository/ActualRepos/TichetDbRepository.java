package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.DialectOverride;
import org.springframework.stereotype.Repository;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Tuple;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Repository.CommonUtils;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.TichetRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TichetDbRepository implements TichetRepository {
    private static final Logger logger = LogManager.getLogger();

    private final Connection connection;
    private final AngajatRepository angajatRepo;
    private final ZborRepository zborRepo;

    public TichetDbRepository(AngajatRepository angajatRepo, ZborRepository zborRepo) {
        this.connection = CommonUtils.getConnection(); // Singleton connection
        this.angajatRepo = angajatRepo;
        this.zborRepo = zborRepo;
    }

    @Override
    public Optional<Tichet> save(Tichet entity) {
        Optional<Tichet> result = findOne(entity.getId());
        if(result.isEmpty()) {
            String sql = "INSERT INTO Tichete (idAngajat, idZbor, numar) VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setLong(1, entity.getAngajat().getId());
                pstmt.setLong(2, entity.getZbor().getId());
                pstmt.setInt(3, entity.getNumar());
                pstmt.executeUpdate();
                return Optional.empty();
            } catch (SQLException e) {
                logger.error("Eroare la salvare Tichete: {}", entity, e);
            }
            return Optional.of(entity);
        }
        Tichet tichetExistente = result.get();
        entity.setNumar(entity.getNumar() + tichetExistente.getNumar());
        update(entity);
        return Optional.of(entity);
    }

    @Override
    public Optional<Tichet> delete(Tuple<Long, Long> id) {
        String sql = "DELETE FROM Tichete WHERE idAngajat = ? and idZbor = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, id.getFirst());
            pstmt.setLong(2, id.getSecond());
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
        String sql = "SELECT * FROM Tichete WHERE idAngajat = ? and idZbor = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, id.getFirst());
            pstmt.setLong(2, id.getSecond());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Long idAngajat = rs.getLong("idAngajat");
                Long idZbor = rs.getLong("idZbor");

                Optional<Angajat> angajat = angajatRepo.findOne(idAngajat);
                Optional<Zbor> zbor = zborRepo.findOne(idZbor);

                if (angajat.isPresent() && zbor.isPresent()) {
                    Tichet tichet = new Tichet(angajat.get(), zbor.get(), rs.getInt("numar"));
                    return Optional.of(tichet);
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
        String sql = "UPDATE Tichete SET numar=? WHERE idAngajat=? and idZbor=?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(2, entity.getAngajat().getId());
            pstmt.setLong(3, entity.getZbor().getId());
            pstmt.setInt(1, entity.getNumar());
            pstmt.executeUpdate();
            return Optional.of(entity);
        } catch (SQLException e) {
            logger.error("Eroare la salvare Tichete: {}", entity, e);
        }
        return Optional.empty();
    }

    @Override
    public Integer getNumberOfTichets(Long idZbor) {
        String sql = "SELECT SUM(numar) AS cate FROM Tichete WHERE idZbor = ?";
        int cate = 0;
        try (PreparedStatement pstmt = connection.prepareStatement(sql))
        {
            pstmt.setLong(1, idZbor);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                cate = rs.getInt("cate");
            }
        } catch (SQLException e) {
            logger.error("Eroare la getAll Tichete: {}", e, e);
        }
        return cate;
    }
}
