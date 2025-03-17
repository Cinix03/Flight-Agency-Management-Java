package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Domain.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ZborRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {
    List<E> findFlightsByDestinationAndDate(String destination, LocalDateTime date);
}
