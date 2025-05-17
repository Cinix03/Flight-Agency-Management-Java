package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/zboruri")
public class ZborController {
    private final IAgentiiService agentiiService;
    @Autowired
    public ZborController(IAgentiiService agentiiService) {
        this.agentiiService = agentiiService;
    }

    @GetMapping
    public ResponseEntity<List<Zbor>> getZboruri(){
        try{
            List<Zbor> zboruri = agentiiService.getZboruriAvailable();
            return ResponseEntity.ok(zboruri);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/filtrate")
    public ResponseEntity<List<Zbor>> getZboruriFiltrate(@RequestParam String data,
                                                         @RequestParam String destinatie){
        try{
            LocalDate localDate = LocalDate.parse(data);
            List<Zbor> zboruri = agentiiService.getZboruriDataSiDestinatie(localDate, destinatie);
            return ResponseEntity.ok(zboruri);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/destinatii")
    public ResponseEntity<List<String>> getDestinatii(){
        try{
            List<String> destinatii = agentiiService.getDestinatii();
            return ResponseEntity.ok(destinatii);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
