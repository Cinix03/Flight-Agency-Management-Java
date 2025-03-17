package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Domain.Agentie;
import ro.mpp2025.Domain.Entity;

import java.util.Optional;

public interface AgentieRepository extends Repository<Long, Agentie> {
    public Optional<Agentie> findByName(String name);
}
