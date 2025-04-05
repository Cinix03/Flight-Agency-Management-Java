package ro.mpp2025;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Models.Angajat;
import ro.mpp2025.Repository.ActualRepos.AgentieDbRepository;
import ro.mpp2025.Repository.ActualRepos.AngajatDbRepository;
import ro.mpp2025.Repository.ActualRepos.TichetDbRepository;
import ro.mpp2025.Repository.ActualRepos.ZborDbRepository;
import ro.mpp2025.Repository.Interfaces.AgentieRepository;
import ro.mpp2025.Repository.Interfaces.AngajatRepository;
import ro.mpp2025.Repository.Interfaces.TichetRepository;
import ro.mpp2025.Repository.Interfaces.ZborRepository;
import ro.mpp2025.Server.AgentiiServiceImpl;
import ro.mpp2025.Services.IAgentiiService;


public class StartRpcServer {
    private static int defaultPort = 55555;
    private static Logger log = LogManager.getLogger(StartRpcServer.class);

    public static void main(String[] args) {
        AgentieDbRepository agentieRepo = new AgentieDbRepository();
        AngajatRepository angajatRepo = new AngajatDbRepository(agentieRepo);
        ZborRepository zborRepo = new ZborDbRepository();
        TichetRepository tichetRepo = new TichetDbRepository(angajatRepo, zborRepo);
        IAgentiiService agentiiServiceImpl = new AgentiiServiceImpl(agentieRepo, angajatRepo, tichetRepo, zborRepo);

        int agentiiServerPort = defaultPort;

        AbstractServer server = new AgentiiRpcConcurrentServer(agentiiServerPort, agentiiServiceImpl);
        try{
            server.start();
        }catch(Exception e){
            log.error("Error opening server: " + e);
        }finally {
            try{
                server.stop();
            }catch(Exception e){
                log.error("Error stopping server" + e);
            }
        }
    }
}
