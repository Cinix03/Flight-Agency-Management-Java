package ro.mpp2025.Repository.ActualRepos;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Repository.HibernateUtils;
import ro.mpp2025.Repository.Interfaces.ZborRepository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Repository
public class ZborHibernateRepository implements ZborRepository {
    private static final Logger logger = LogManager.getLogger(ZborHibernateRepository.class);

    @Override
    public Optional<Zbor> save(Zbor entity) {
        try {
            // Folosim session.save() pentru a obține ID generat de DB imediat
            Long generatedId = HibernateUtils.inTransaction((Function<Session, Long>) session -> {
                Object id = session.save(entity);
                session.flush();
                return (Long) id;
            });
            // Setăm ID-ul entității
            entity.setId(generatedId);
            logger.info("Zbor salvat cu succes cu id-ul generat: {}", generatedId);
            // Returnăm entitatea completă
            return Optional.of(entity);
        } catch (Exception e) {
            logger.error("Eroare la salvarea zborului: {}", entity, e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Zbor> delete(Long id) {
        try {
            HibernateUtils.inTransaction((Function<Session, Void>) session -> {
                Zbor existing = session.get(Zbor.class, id);
                if (existing != null) {
                    session.remove(existing);
                    logger.info("Zbor sters cu succes: id={}", id);
                }
                return null;
            });
            return Optional.empty();
        } catch (Exception e) {
            logger.error("Eroare la stergerea zborului cu id={}", id, e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Zbor> findOne(Long id) {
        try {
            Zbor result = HibernateUtils.inTransaction((Function<Session, Zbor>) session ->
                    session.get(Zbor.class, id)
            );
            if (result != null) {
                logger.info("Zbor gasit: {}", result);
            }
            return Optional.ofNullable(result);
        } catch (Exception e) {
            logger.error("Eroare la cautarea zborului cu id={}", id, e);
            return Optional.empty();
        }
    }

    @Override
    public List<Zbor> getAll() {
        try {
            List<Zbor> zboruri = HibernateUtils.inTransaction((Function<Session, List<Zbor>>) session ->
                    session.createQuery("from Zbor", Zbor.class).getResultList()
            );
            logger.info("Lista de zboruri incarcata cu succes, {} zboruri gasite", zboruri.size());
            return zboruri;
        } catch (Exception e) {
            logger.error("Eroare la incarcarea listei de zboruri", e);
            return new ArrayList<>();
        }
    }

    @Override
    public Optional<Zbor> update(Zbor entity) {
        try {
            HibernateUtils.inTransaction((Function<Session, Zbor>) session -> {
                session.merge(entity);
                return entity;
            });
            logger.info("Zbor actualizat cu succes: {}", entity);
            return Optional.of(entity);
        } catch (Exception e) {
            logger.error("Eroare la actualizarea zborului: {}", entity, e);
            return Optional.of(entity);
        }
    }

    @Override
    public List<Zbor> findFlightsByDestinationAndDate(String destination, LocalDate date) {
        try {
            return HibernateUtils.inTransaction((Function<Session, List<Zbor>>) session -> {
                // Folosim exact același query ca în DbRepository
                String sql = "SELECT z.id, z.destinatia, z.data_si_ora_plecarii, z.aeroport, z.numar_locuri_disponibile, z.pret, SUM(t.numar) AS numar FROM Zboruri z " +
                        "LEFT JOIN Tichete t ON t.idZbor=z.id "+
                        "GROUP BY z.id "+
                        "HAVING (numar < z.numar_locuri_disponibile OR COUNT(numar)=0) AND destinatia = ? AND data_si_ora_plecarii BETWEEN ? AND ?";

                List<Object[]> results = session.createNativeQuery(sql)
                        .setParameter(1, destination)
                        .setParameter(2, date.toString() + " 00:00:00")
                        .setParameter(3, date.toString() + " 23:59:59")
                        .getResultList();

                List<Zbor> zboruri = new ArrayList<>();
                for (Object[] row : results) {
                    Long id = ((Number) row[0]).longValue();
                    String dest = (String) row[1];
                    // Gestionăm diferite tipuri posibile pentru data și ora
                    LocalDateTime dataOra;
                    if (row[2] instanceof java.sql.Timestamp) {
                        dataOra = ((java.sql.Timestamp) row[2]).toLocalDateTime();
                    } else if (row[2] instanceof java.sql.Date) {
                        dataOra = ((java.sql.Date) row[2]).toLocalDate().atStartOfDay();
                    } else {
                        // Încercăm să facem parse din string dacă este necesar
                        dataOra = Timestamp.valueOf(row[2].toString()).toLocalDateTime();
                    }
                    String aeroport = (String) row[3];
                    int locuriTotale = ((Number) row[4]).intValue();
                    double pret = ((Number) row[5]).doubleValue();

                    // Calculăm locurile disponibile exact ca în DbRepository
                    int locuriOcupate = row[6] != null ? ((Number) row[6]).intValue() : 0;
                    int locuriDisponibile = locuriTotale - locuriOcupate;

                    Zbor zbor = new Zbor(id, dest, dataOra, aeroport, locuriDisponibile, pret);
                    zboruri.add(zbor);
                }

                return zboruri;
            });
        } catch (Exception e) {
            logger.error("Eroare la filtrare zboruri", e);
            throw new RuntimeException("Eroare la căutarea zborurilor", e);
        }
    }

    @Override
    public List<String> findAllDestinations() {
        try {
            return HibernateUtils.inTransaction((Function<Session, List<String>>) session ->
                    session.createQuery("select distinct z.destinatia from Zbor z", String.class).getResultList()
            );
        } catch (Exception e) {
            logger.error("Eroare la obținerea destinațiilor", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<String> findAllAirports() {
        try {
            return HibernateUtils.inTransaction((Function<Session, List<String>>) session ->
                    session.createQuery("select distinct z.aeroport from Zbor z", String.class).getResultList()
            );
        } catch (Exception e) {
            logger.error("Eroare la obținerea aeroporturilor", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Zbor> findAllFlightsAvailable() {
        try {
            return HibernateUtils.inTransaction((Function<Session, List<Zbor>>) session -> {
                // Folosim exact același query ca în DbRepository
                String sql = "SELECT z.id, z.destinatia, z.data_si_ora_plecarii, z.aeroport, z.numar_locuri_disponibile, z.pret, SUM(t.numar) AS numar FROM Zboruri z " +
                        "LEFT JOIN Tichete t ON t.idZbor=z.id "+
                        "GROUP BY z.id "+
                        "HAVING numar < z.numar_locuri_disponibile OR COUNT(numar)=0";

                List<Object[]> results = session.createNativeQuery(sql)
                        .getResultList();

                List<Zbor> zboruri = new ArrayList<>();
                for (Object[] row : results) {
                    Long id = ((Number) row[0]).longValue();
                    String dest = (String) row[1];
                    // Gestionăm diferite tipuri posibile pentru data și ora
                    LocalDateTime dataOra;
                    if (row[2] instanceof java.sql.Timestamp) {
                        dataOra = ((java.sql.Timestamp) row[2]).toLocalDateTime();
                    } else if (row[2] instanceof java.sql.Date) {
                        dataOra = ((java.sql.Date) row[2]).toLocalDate().atStartOfDay();
                    } else {
                        // Încercăm să facem parse din string dacă este necesar
                        dataOra = Timestamp.valueOf(row[2].toString()).toLocalDateTime();
                    }
                    String aeroport = (String) row[3];
                    int locuriTotale = ((Number) row[4]).intValue();
                    double pret = ((Number) row[5]).doubleValue();

                    // Calculăm locurile disponibile exact ca în DbRepository
                    int locuriOcupate = row[6] != null ? ((Number) row[6]).intValue() : 0;
                    int locuriDisponibile = locuriTotale - locuriOcupate;

                    Zbor zbor = new Zbor(id, dest, dataOra, aeroport, locuriDisponibile, pret);
                    zboruri.add(zbor);
                }

                logger.info("Lista de zboruri disponibile incarcata cu succes, {} zboruri gasite", zboruri.size());
                return zboruri;
            });
        } catch (Exception e) {
            logger.error("Eroare la incarcarea listei de zboruri disponibile", e);
            return new ArrayList<>();
        }
    }
}
