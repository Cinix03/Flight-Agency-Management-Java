package ro.mpp2025.Repository;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static String URL = "";
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getInstance() {
        Properties props=new Properties();
        try {
            props.load(new FileReader("BD.config"));
        } catch (IOException e) {
            System.out.println("Cannot find bd.config "+e);
        }
        URL= props.getProperty("url");
        System.out.println(URL);
        if (connection == null) {
            synchronized (DatabaseConnection.class) {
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
