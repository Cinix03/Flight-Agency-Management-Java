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
import ro.mpp2025.security.JwtUtil;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@CrossOrigin(origins="*")
@RestController
@RequestMapping("/api/auth")
public class AngajatController {

    private final IAgentiiService agentiiService;
    private final JwtUtil jwtUtil;

    @Autowired
    public AngajatController(IAgentiiService agentiiService, JwtUtil jwtUtil) {
        this.agentiiService = agentiiService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping(path="/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try{
            Angajat angajat = new Angajat();
            angajat.setUsername(req.getUsername());
            angajat.setPassword(req.getPassword());
            Angajat loggedInAngajat = agentiiService.login(angajat, null);
            final String jwt = jwtUtil.generateToken(loggedInAngajat.getUsername());
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("angajat", new AngajatDto(
                    loggedInAngajat.getId(),
                    loggedInAngajat.getUsername(),
                    loggedInAngajat.getPrenume(),
                    loggedInAngajat.getNume())
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping(path="/register",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AngajatDto> register(@RequestBody RegisterRequest req) {
        try{
            Angajat angajat = new Angajat();
            angajat.setUsername(req.getUsername());
            angajat.setPassword(req.getPassword());
            angajat.setNume(req.getNume());
            angajat.setPrenume(req.getPrenume());
            agentiiService.register(angajat);
            AngajatDto angajatDto = new AngajatDto();
            angajatDto.setNume(req.getNume());
            angajatDto.setPrenume(req.getPrenume());
            angajatDto.setUsername(req.getUsername());
            return ResponseEntity.ok(angajatDto);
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
