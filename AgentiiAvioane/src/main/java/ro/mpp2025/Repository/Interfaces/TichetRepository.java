package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Domain.Entity;

public interface TichetRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

}
