package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Models.Zbor;

import java.time.LocalDate;
import java.util.List;

public interface ZborRepository extends Repository<Long, Zbor> {
    List<Zbor> findFlightsByDestinationAndDate(String destination, LocalDate date);
    List<String> findAllDestinations();
    List<String> findAllAirports();
    List<Zbor> findAllFlightsAvailable();
}
