package ro.mpp2025;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Repository.ActualRepos.AgentieDbRepository;
import ro.mpp2025.Repository.ActualRepos.AngajatDbRepository;
import ro.mpp2025.Repository.DatabaseConnection;

import java.sql.Connection;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);
    public static void main(String[] args) {
        logger.info("Start");
        AgentieDbRepository repoAge = new AgentieDbRepository();
        //AngajatDbRepository repoAng = new AngajatDbRepository(repoAge);
        System.out.println("AgentieDbRepository");
        System.out.println(repoAge.getAll());
    }
}
