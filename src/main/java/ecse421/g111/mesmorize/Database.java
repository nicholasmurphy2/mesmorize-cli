package ecse421.g111.mesmorize;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private String url;
    private String username;
    private String password;

    public Database(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(this.url, this.username, this.password);
    }

    public void test() {
        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM ACCOUNTS");
            while (rs.next()) {
                String email = rs.getString("email");
                System.out.println(email);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("unable to test");
        }
    }
}
