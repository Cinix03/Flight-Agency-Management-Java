package ro.mpp2025;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Models.Tichet;
import ro.mpp2025.Models.Zbor;
import ro.mpp2025.Services.IAgentiiService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@RestController
@RequestMapping("/api/tichete")
@CrossOrigin(origins="*")
public class TichetController {
    private final IAgentiiService agentiiService;
    private final Sinks.Many<Tichet> flightSink = Sinks.many().multicast().onBackpressureBuffer();

    @Autowired
    public TichetController(IAgentiiService agentiiService) {
        this.agentiiService = agentiiService;
    }
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @EventListener
    public ResponseEntity<Void> tichete(@RequestBody TichetRequest req) {
        try{
            Angajat ang = new Angajat();
            ang.setId(req.getIdAngajat());
            Zbor zbor = new Zbor();
            zbor.setId(req.getIdZbor());
            Tichet tichet = new Tichet(ang, zbor, req.getNumarLocuri());
            agentiiService.addTichet(tichet);
            flightSink.tryEmitNext(tichet);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping(path="/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Tichet> streamFlights(){
        return flightSink.asFlux();
    }

}
