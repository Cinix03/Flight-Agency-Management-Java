package ro.mpp2025.Service;

import ro.mpp2025.Domain.Agentie;
import ro.mpp2025.Repository.Interfaces.AgentieRepository;

import java.util.Optional;

public class AgentieService {
    private AgentieRepository agentieRepository;

    public AgentieService(AgentieRepository agentieRepository) {
        this.agentieRepository = agentieRepository;
    }

    public Agentie getAgentieByNume(String nume) {
        Optional<Agentie> op = agentieRepository.findByName(nume);
        return op.orElseGet(Agentie::new);
    }
}
