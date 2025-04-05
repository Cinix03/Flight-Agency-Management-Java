package ro.mpp2025.Services;

import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;

import java.time.LocalDate;
import java.util.List;

public interface IAgentiiService {
    public Angajat login(Angajat username, IAgentiiObserver client);
    void register(Angajat username);
    public void addTichet(Tichet tichet);
    public List<Zbor> getZboruriDataSiDestinatie(LocalDate date, String destinatie);
    public List<String> getDestinatii();
    public List<Zbor> getZboruriAvailable();
    public void logout(Angajat angajat, IAgentiiObserver client);
}
