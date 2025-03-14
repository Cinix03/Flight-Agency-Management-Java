package ro.mpp2025.Repository;

import ro.mpp2025.Domain.Entity;

public interface TichetRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

}
