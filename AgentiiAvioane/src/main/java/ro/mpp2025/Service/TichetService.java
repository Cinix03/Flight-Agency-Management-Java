package ro.mpp2025.Service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Tichet;
import ro.mpp2025.Repository.Interfaces.TichetRepository;

import java.util.Optional;

public class TichetService {
    private TichetRepository repoTichet;
    private static final Logger logger = LogManager.getLogger(TichetService.class);

    public TichetService(TichetRepository repoTichet) {
        this.repoTichet = repoTichet;
    }

    public Optional<Tichet> addTichet(Tichet tichet) {
        return repoTichet.save(tichet);
    }

    public Integer getNumberOfTichets(Long idZbor) {
        return repoTichet.getNumberOfTichets(idZbor);
    }

}
