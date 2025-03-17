package ro.mpp2025.Repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ro.mpp2025.Main;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static String URL = "";
    private static volatile Connection connection = null;
    private static final Logger logger = LogManager.getLogger(DatabaseConnection.class);


    private DatabaseConnection() {}

    private static void setUrl(){
        Properties props=new Properties();
        try {
            props.load(new FileReader("BD.config"));
        } catch (IOException e) {
            System.out.println("Cannot find bd.config "+e);
        }
        URL= props.getProperty("url");
    }

    public static Connection getInstance() {
        setUrl();
        if (connection == null) {
            synchronized (DatabaseConnection.class) {
                if (connection == null) {
                    try {
                        connection = DriverManager.getConnection(URL);
                        logger.info("Connected to database");
                    } catch (SQLException e) {
                        logger.error("Eroare in DbConnection ", e);
                        throw new RuntimeException("Eroare la conectarea la baza de date.");
                    }
                }
            }
        }
        return connection;
    }
}
