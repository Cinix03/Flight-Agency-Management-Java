package ro.mpp2025.Repository.Interfaces;



import ro.mpp2025.Models.Entity;

import java.util.List;
import java.util.Optional;

public interface Repository<ID, E extends Entity<ID>> {
    Optional<E> save(E entity);
    Optional<E> delete(ID id);
    Optional<E> findOne(ID id);
    List<E> getAll();
    Optional<E> update(E entity);

}
