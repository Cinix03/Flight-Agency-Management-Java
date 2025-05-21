package ro.mpp2025.Server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import ro.mpp2025.Models.Agentie;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Repository.Interfaces.AgentieRepository;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.TichetRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;
import ro.mpp2025.Services.Crypt;
import ro.mpp2025.Services.IAgentiiObserver;
import ro.mpp2025.Services.IAgentiiService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Service
public class AgentiiServiceImpl implements IAgentiiService {
    private static final Logger logger = LogManager.getLogger(AgentiiServiceImpl.class);

    private final AgentieRepository agentieRepository;
    private final AngajatRepository angajatRepository;
    private final TichetRepository tichetRepository;
    private final ZborRepository zborRepository;
    private Map<String, IAgentiiObserver> loggedClients = new HashMap<>();

    public AgentiiServiceImpl(AgentieRepository agentieRepository, AngajatRepository angajatRepository,
                              TichetRepository tichetRepository, ZborRepository zborRepository) {
        this.agentieRepository = agentieRepository;
        this.angajatRepository = angajatRepository;
        this.tichetRepository = tichetRepository;
        this.zborRepository = zborRepository;
    }

    // Metode din AgentieService
    public Agentie getAgentieByNume(String nume) {
        Optional<Agentie> op = agentieRepository.findByName(nume);
        return op.orElseGet(Agentie::new);
    }

    // Metode din AngajatService
    public Angajat registerAngajat(Angajat angajat, IAgentiiObserver client) {
        try {
            angajatRepository.save(angajat);
            return angajat;
        } catch (Exception e) {
            logger.error(e);
            throw new RuntimeException();
        }
    }

    public Angajat login(Angajat angajat, IAgentiiObserver client) {
        Optional<Angajat> angajatCompare = angajatRepository.getAngajatByUsername(angajat.getUsername());
        if(angajatCompare.isPresent() && loggedClients.get(angajat.getUsername())==null && Crypt.checkPassword(angajat.getPassword(),angajatCompare.get().getPassword())) {
            loggedClients.put(angajatCompare.get().getUsername(), client);
            logger.info(angajatCompare.get().getId() + " logged in");
            return angajatCompare.get();
        }
        else {
            throw new RuntimeException("Angajat " + angajat.getUsername() + " non trovato");
        }
    }

    @Override
    public Angajat getAngajatByUsername(String username) {
        return angajatRepository.getAngajatByUsername(username).orElse(null);
    }

    @Override
    public Zbor addZbor(Zbor zbor) {
        return zborRepository.save(zbor).orElse(null);
    }

    @Override
    public Zbor deleteZbor(Zbor zbor) {
        return zborRepository.delete(zbor.getId()).orElse(null);
    }

    @Override
    public Zbor findZborById(Long id) {
        return zborRepository.findOne(id).orElse(null);
    }


    @Override
    public Zbor modifyZbor(Zbor zbor) {
        return zborRepository.update(zbor).orElse(null);
    }

    @Override
    public void register(Angajat username) {
        if(angajatRepository.getAngajatByUsername(username.getUsername()).isPresent()) {
            throw new RuntimeException("Angajat " + username.getUsername() + " already exists");
        }
        username.setPassword(Crypt.encrypt(username.getPassword()));
        angajatRepository.save(username);
    }

    // Metode din TichetService
    public synchronized void addTichet(Tichet tichet) {
        tichetRepository.save(tichet);
        notifyAngajatAddedTichet(tichet);
    }

    private final int defaultThreadsNo=5;

    private void notifyAngajatAddedTichet(Tichet tichet) throws RuntimeException {
        Iterable<Angajat> angajati= angajatRepository.getAll();
        System.out.println(angajati.toString());

        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);
        for (Angajat angajat : angajati) {
            IAgentiiObserver client = loggedClients.get(angajat.getUsername());
            if(client != null) {
                executor.execute(() ->{
                   try{
                       client.tichetCumparat(tichet);
                   }catch (Exception e) {
                       System.out.println("Eroare la notificare: " + e.getMessage());
                   }
                });
            }
        }
    }

    public synchronized void logout(Angajat angajat, IAgentiiObserver client) {
        IAgentiiObserver localClient = loggedClients.get(angajat.getUsername());
        if(localClient == null)
            throw new RuntimeException("User" + angajat.getUsername() + " not logged in");
        loggedClients.remove(angajat.getUsername());
    }

    public Integer getNumberOfTichets(Long idZbor) {
        return tichetRepository.getNumberOfTichets(idZbor);
    }

    // Metode din ZborService
    public List<Zbor> getZboruri() {
        return zborRepository.getAll();
    }

    public List<Zbor> getZboruriDataSiDestinatie(LocalDate date, String destinatie) {
        return zborRepository.findFlightsByDestinationAndDate(destinatie, date);
    }

    public List<String> getDestinatii() {
        return zborRepository.findAllDestinations();
    }

    public List<String> getAeroporturi() {
        return zborRepository.findAllAirports();
    }

    public List<Zbor> getZboruriAvailable() {
        return zborRepository.findAllFlightsAvailable();
    }
}
