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

    public List<StudyItem> searchStudyItems(int folderId, String searchQuery) {
        List<StudyItem> studyItems = new ArrayList<>();
        String sqlQueryString = """
            WITH all_folder (id, level) AS (
                SELECT id, 1 AS level
                FROM folders
                WHERE id = ?
                UNION ALL
                SELECT f.id, af.level + 1
                FROM folders f, all_folder af
                WHERE f.parent_folder_id = af.id AND af.level < 5
            )
            SELECT si.id, si.folder_id, si.name, si.description
            FROM study_items si
            JOIN all_folder af ON si.folder_id = af.id
            JOIN folders f ON si.folder_id = f.id
            JOIN accounts a ON f.account_email = a.email
            WHERE a.email = ?
            AND si.name LIKE ?;
        """;
        try (
            Connection conn = db.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) 
        {
            stmt.setInt(1, folderId);
            stmt.setString(2, principal.email());
            stmt.setString(3, "%"+searchQuery+"%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int folder = rs.getInt("folder_id");
                    String name = rs.getString("name");
                    String description = rs.getString("description");
    
                    studyItems.add(new StudyItem(id, folder, name, description));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to search for study items");
        }
        return studyItems;
    }

}
