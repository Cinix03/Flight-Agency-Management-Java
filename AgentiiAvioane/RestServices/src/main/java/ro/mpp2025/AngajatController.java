package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.AngajatDto;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiService;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins="*")
@RestController
@RequestMapping("/api/auth")
public class AngajatController {

    private final IAgentiiService agentiiService;

    @Autowired
    public AngajatController(IAgentiiService agentiiService) {
        this.agentiiService = agentiiService;
    }

    @PostMapping(path="/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AngajatDto> login(@RequestBody LoginRequest req) {
        try{
            Angajat angajat = new Angajat();
            angajat.setUsername(req.getUsername());
            angajat.setPassword(req.getPassword());
            Angajat loggedInAngajat = agentiiService.login(angajat, null);
            return ResponseEntity.ok(new AngajatDto(loggedInAngajat.getId(), loggedInAngajat.getUsername(), loggedInAngajat.getPrenume(), loggedInAngajat.getNume()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Angajat> register(@RequestBody Angajat angajat) {
        try{
            agentiiService.register(angajat);
            return ResponseEntity.ok(angajat);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Angajat angajat) {
        try{
            agentiiService.logout(angajat, null);
            return ResponseEntity.ok().build();
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

}
