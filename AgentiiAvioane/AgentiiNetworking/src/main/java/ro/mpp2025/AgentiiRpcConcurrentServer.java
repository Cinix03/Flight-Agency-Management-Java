package ro.mpp2025;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Services.IAgentiiService;

import java.net.Socket;
//modificat protocol de transfer
public class AgentiiRpcConcurrentServer extends AbsConcurrentServer {
    private IAgentiiService agentiiServer;
    private static Logger logger = LogManager.getLogger(AgentiiRpcConcurrentServer.class);
    public AgentiiRpcConcurrentServer(int port, IAgentiiService chatServer) {
        super(port);
        this.agentiiServer = chatServer;
        logger.info("Chat- ChatRpcConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
        // ChatClientRpcWorker worker=new ChatClientRpcWorker(chatServer, client);
        AgentiiClientRpcWorker worker=new AgentiiClientRpcWorker(agentiiServer, client);

        Thread tw=new Thread(worker);
        return tw;
    }

    @Override
    public void stop(){
        logger.info("Stopping services ...");
    }
}


