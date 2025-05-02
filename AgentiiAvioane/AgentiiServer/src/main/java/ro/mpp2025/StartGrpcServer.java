package ro.mpp2025;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

public class StartGrpcServer {
    private static final Logger log = LogManager.getLogger(StartGrpcServer.class);
    private static final int GRPC_PORT = 50051;

    public static void main(String[] args) {
        // 1) Instanţiem repo-urile şi service-ul de business (fix ca în RPC-ul vechi)
        AgentieRepository agentieRepo = new AgentieDbRepository();
        AngajatRepository angajatRepo = new AngajatDbRepository(agentieRepo);
        TichetRepository tichetRepo   = new TichetDbRepository(angajatRepo, new ZborDbRepository());
        ZborRepository zborRepo       = new ZborDbRepository();
        IAgentiiService business      = new AgentiiServiceImpl(agentieRepo, angajatRepo, tichetRepo, zborRepo);

        try {
            // 2) Creăm adapter-ul gRPC care delegă la business
            AgentiiGrpcAdapter grpcAdapter = new AgentiiGrpcAdapter(business);

            // 3) Pornim serverul gRPC
            Server server = ServerBuilder
                    .forPort(GRPC_PORT)
                    .addService(grpcAdapter)
                    .build()
                    .start();

            log.info("gRPC server pornit pe port " + GRPC_PORT);
            server.awaitTermination();

        } catch (Exception e) {
            log.error("Eroare la pornirea gRPC server: ", e);
        }
    }
}
