package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Services.IAgentiiService;

@RestController
@RequestMapping("/api/tichete")
public class TichetController {
    private final IAgentiiService agentiiService;

    @Autowired
    public TichetController(IAgentiiService agentiiService) {
        this.agentiiService = agentiiService;
    }
    @PostMapping
    public ResponseEntity<Void> tichete(@RequestBody Tichet tichet) {
        try{
            agentiiService.addTichet(tichet);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

}
