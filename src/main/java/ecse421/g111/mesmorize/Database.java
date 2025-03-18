package ecse421.g111.mesmorize;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private String url;
    private String username;
    private String password;

    public Database(PropertyManager resourceManager) {
        this.url = resourceManager.getProperty("database.url");
        this.username = resourceManager.getProperty("database.username");
        this.password = resourceManager.getProperty("database.password");
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(this.url, this.username, this.password);
    }
}
