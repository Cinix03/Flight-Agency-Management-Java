package ro.mpp2025.Services;

import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;

import java.time.LocalDate;
import java.util.List;

public interface IAgentiiService {
    Angajat login(Angajat username, IAgentiiObserver client);
    Angajat getAngajatByUsername(String username);
    void register(Angajat username);
    void addTichet(Tichet tichet);
    List<Zbor> getZboruriDataSiDestinatie(LocalDate date, String destinatie);
    List<String> getDestinatii();
    List<Zbor> getZboruriAvailable();
    void logout(Angajat angajat, IAgentiiObserver client);
}
