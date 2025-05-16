package ro.mpp2025;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mpp2025.Services.IAgentiiService;

@RestController
@RequestMapping("/api")
public class AngajatController {
    IAgentiiService agentiiService;

}
