package ro.mpp2025.Service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Domain.Angajat;
import ro.mpp2025.Main;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;

import java.util.Optional;

public class AngajatService {
    private AngajatRepository angajatRepo;
    private static final Logger logger = LogManager.getLogger(AngajatService.class);

    public AngajatService(AngajatRepository angajatRepo) {
        this.angajatRepo = angajatRepo;
    }

    public Angajat registerAngajat(Angajat angajat) {
        Angajat angajatEroare= new Angajat();
        try{
            angajatRepo.save(angajat);
        }catch(Exception e){
            logger.error(e);
        }
        return angajatEroare;
    }

    public Angajat getAngajatByUsername(String username) {
        Optional<Angajat> angajat = angajatRepo.getAngajatByUsername(username);
        return angajat.orElseGet(Angajat::new);
    }


}
