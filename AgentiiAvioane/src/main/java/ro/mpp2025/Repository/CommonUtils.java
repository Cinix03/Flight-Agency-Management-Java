package ro.mpp2025.Repository;

import java.sql.Connection;

public class CommonUtils {
    public static Connection getConnection(){
        return DatabaseConnection.getInstance();
    }
}
