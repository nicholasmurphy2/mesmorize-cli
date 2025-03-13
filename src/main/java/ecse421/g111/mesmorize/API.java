package ecse421.g111.mesmorize;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class API {
    private final Database db;

    public API(Database db) {
        this.db = db;
    }

    public List<String> allEmails() {
        try (
                Connection conn = db.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT email FROM ACCOUNTS")) {

            List<String> emails = new ArrayList<String>();
            while (rs.next()) {
                String email = rs.getString("email");
                emails.add(email);
            }

            return emails;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("unable to test");
        }
    }

}
