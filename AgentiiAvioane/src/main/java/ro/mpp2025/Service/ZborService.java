package ro.mpp2025.Service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Zbor;
import ro.mpp2025.Repository.Interfaces.ZborRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public class ZborService {
    private static final Logger logger = LogManager.getLogger(ZborService.class);
    private final ZborRepository zborRepository;

    public ZborService(ZborRepository zborRepository) {
        this.zborRepository = zborRepository;
    }

    public List<Zbor> getZboruri() {
        return zborRepository.getAll();
    }

    public List<Zbor> getZboruriDataSiDestinatie(LocalDate date, String destinatie) {
        return zborRepository.findFlightsByDestinationAndDate(destinatie, date);
    }

    public List<String> getDestinatii(){
        return zborRepository.findAllDestinations();
    }

    public List<String> getAeroporturi(){
        return zborRepository.findAllAirports();
    }

    public List<Zbor> getZboruriAvailable(){
        return zborRepository.findAllFlightsAvailable();
    }
}
