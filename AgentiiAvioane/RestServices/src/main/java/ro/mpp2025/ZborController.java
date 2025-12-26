package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiService;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/zboruri")
@CrossOrigin(origins="*")
public class ZborController {
    private final IAgentiiService agentiiService;

    @Autowired
    public ZborController(IAgentiiService agentiiService) {
        this.agentiiService = agentiiService;
    }

    @GetMapping
    public ResponseEntity<List<Zbor>> getZboruri() {
        List<Zbor> zboruri = agentiiService.getZboruriAvailable();
        return ResponseEntity.ok(zboruri);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Zbor> getZborById(@PathVariable Long id) {
        try {
            Zbor zbor = agentiiService.findZborById(id);
            if (zbor != null) {
                return ResponseEntity.ok(zbor);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/filtrate")
    public ResponseEntity<List<Zbor>> getZboruriFiltrate(@RequestParam String data,
                                                         @RequestParam String destinatia){
        try {
            LocalDate localDate = LocalDate.parse(data);
            List<Zbor> zboruri = agentiiService.getZboruriDataSiDestinatie(localDate, destinatia);
            return ResponseEntity.ok(zboruri);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/destinatii")
    public ResponseEntity<List<String>> getDestinatii(){
        try {
            List<String> destinatii = agentiiService.getDestinatii();
            return ResponseEntity.ok(destinatii);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Zbor> addZbor(@RequestBody Zbor zbor) {
        try {
            Zbor saved = agentiiService.addZbor(zbor);
            if(saved.getId() == null)
                throw new Exception("Zbor incorect");
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Zbor> updateZbor(@PathVariable Long id, @RequestBody Zbor zbor) {
        try {
            // ne asigurăm că id-ul din body e același
            zbor.setId(id);
            Zbor updated = agentiiService.modifyZbor(zbor);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZbor(@PathVariable Long id) {
        try {
            agentiiService.deleteZbor(new Zbor() {{ setId(id); }});
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}


