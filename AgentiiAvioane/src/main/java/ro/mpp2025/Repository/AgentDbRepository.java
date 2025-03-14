package ro.mpp2025.Repository;

import ro.mpp2025.Domain.Entity;

import java.util.List;
import java.util.Optional;

public class AgentDbRepository<ID, E extends Entity<ID>> implements AgentRepository<ID, E> {

    @Override
    public Optional<E> save(E entity) {
        return Optional.empty();
    }

    @Override
    public Optional<E> delete(ID id) {
        return Optional.empty();
    }

    @Override
    public Optional<E> findOne(ID id) {
        return Optional.empty();
    }

    @Override
    public List<E> getAll() {
        return List.of();
    }

    @Override
    public Optional<E> update(E entity) {
        return Optional.empty();
    }
}
