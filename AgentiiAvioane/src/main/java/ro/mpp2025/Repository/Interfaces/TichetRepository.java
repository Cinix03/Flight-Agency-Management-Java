package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Domain.Entity;
import ro.mpp2025.Domain.Tichet;
import ro.mpp2025.Domain.Tuple;

public interface TichetRepository extends Repository<Tuple<Long, Long>, Tichet> {
    public Integer getNumberOfTichets(Long idZbor);
}
