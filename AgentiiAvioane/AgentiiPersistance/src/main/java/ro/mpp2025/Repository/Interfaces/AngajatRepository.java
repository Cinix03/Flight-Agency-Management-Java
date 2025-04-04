package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Models.Angajat;

import java.util.Optional;

public interface AngajatRepository extends Repository<Long, Angajat> {
    Optional<Angajat> getAngajatByUsername(String username);
}
