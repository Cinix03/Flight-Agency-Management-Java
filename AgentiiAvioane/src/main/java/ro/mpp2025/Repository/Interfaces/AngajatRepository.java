package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Domain.Entity;

import java.util.Optional;

public interface AngajatRepository extends Repository<Long, Angajat> {
    public Optional<Angajat> getAngajatByUsername(String username);
}
