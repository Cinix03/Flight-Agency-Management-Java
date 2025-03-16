package ro.mpp2025.Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:C:\\Users\\vasil\\IdeaProjects\\mpp-proiect-java-Cinix03\\AgentiiAvioane\\src\\BD\\Zboruri.sqlite";
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getInstance() {
        if (connection == null) {
            synchronized (DatabaseConnection.class) { // Thread-safe
                if (connection == null) {
                    try {
                        connection = DriverManager.getConnection(URL);
                        System.out.println("Conexiunea la baza de date a fost stabilită.");
                    } catch (SQLException e) {
                        e.printStackTrace();
                        throw new RuntimeException("Eroare la conectarea la baza de date.");
                    }
                }
            }
        }
        return connection;
    }
}
