package ro.mpp2025.Repository.Interfaces;

import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Tuple;

public interface TichetRepository extends Repository<Tuple<Long, Long>, Tichet> {
    Integer getNumberOfTichets(Long idZbor);
}
