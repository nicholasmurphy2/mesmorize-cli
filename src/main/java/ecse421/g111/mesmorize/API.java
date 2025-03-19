package ecse421.g111.mesmorize;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class API {
    private final Database db;
    private Account principal;

    public API(Database db) {
        this.db = db;
    }

    public Account principal() {
        return this.principal;
    }

    public Account login(Credentials credentials) {
        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn
                        .prepareStatement("SELECT email, password FROM ACCOUNTS WHERE email = ?")) {

            stmt.setString(1, credentials.email());
            try (ResultSet rs = stmt.executeQuery()) {
                // if account doesnt exist
                if (!rs.next()) {
                    return null;
                }

                // if password is incorrect
                String pass = rs.getString("password");
                if (!pass.equals(credentials.password())) {
                    return null;
                }
            }

            this.principal = new Account(credentials.email());
            return this.principal;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("unable to fetch accounts");
        }
    }

    public void logout() {
        this.principal = null;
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
