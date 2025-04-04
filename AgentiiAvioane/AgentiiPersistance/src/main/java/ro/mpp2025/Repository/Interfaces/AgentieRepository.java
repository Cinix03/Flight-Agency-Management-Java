package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Models.Agentie;

import java.util.Optional;

public interface AgentieRepository extends Repository<Long, Agentie> {
    Optional<Agentie> findByName(String name);
}
