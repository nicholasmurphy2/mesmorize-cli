package ecse421.g111.mesmorize;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.Instant;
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
                PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) {
            stmt.setInt(1, folderId);
            stmt.setString(2, principal.email());
            stmt.setString(3, "%" + searchQuery + "%");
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

    public void deleteItem(int itemId) {
        String[] sqlQueriesString = {
                "DELETE FROM labels WHERE item_id = ?",
                "DELETE FROM group_shared_study_item WHERE item_id = ?",
                "DELETE FROM study_items_practiced WHERE item_id = ?",
                "DELETE FROM internal_content WHERE item_id = ?",
                "DELETE FROM external_content WHERE item_id = ?",
                "DELETE FROM study_items WHERE id = ?"
        };
        try (Connection conn = db.getConnection()) {
            for (String sqlQuery : sqlQueriesString) {
                try (PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
                    stmt.setInt(1, itemId);
                    int rows = stmt.executeUpdate();
                    System.out.println("Completed query: " + sqlQuery + " ---- Deleted " + rows + " rows");
                } catch (SQLException e) {
                    e.printStackTrace();
                    throw new RuntimeException("Unable to delete study item related record for query: " + sqlQuery);
                }
            }
            System.out.println("Successfully deleted study item and all related records.");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to delete study item");
        }
    }

    public void editItemName(int itemId, String newName) {
        String sqlQueryString = """
                    UPDATE study_items
                    SET name = ?
                    WHERE id = ?
                """;
        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) {
            stmt.setString(1, newName);
            stmt.setInt(2, itemId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Successfully updated study item name.");
            } else {
                System.out.println("No study item found with the given ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to edit study item name");
        }
    }

    public void editItemDescription(int itemId, String newDescription) {
        String sqlQueryString = """
                    UPDATE study_items
                    SET description = ?
                    WHERE id = ?
                """;
        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) {
            stmt.setString(1, newDescription);
            stmt.setInt(2, itemId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Successfully updated study item description.");
            } else {
                System.out.println("No study item found with the given ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to edit study item name");
        }
    }

    public void createSession(String name, List<Integer> itemIds) {
        try (Connection conn = db.getConnection();
                PreparedStatement createSession = conn
                        .prepareStatement("INSERT INTO PRACTICE_SESSIONS VALUES (?, NULL, ?, ?, 0.0)");
                PreparedStatement createParticipation = conn
                        .prepareStatement("INSERT INTO PRACTICE_PARTICIPATIONS VALUES (?, ?)");
                PreparedStatement createStudyItemPracticed = conn
                        .prepareStatement("INSERT INTO STUDY_ITEMS_PRACTICED VALUES (?, ?)")

        ) {
            conn.setAutoCommit(false);
            int sessionId = generateID("PRACTICE_SESSIONS");
            createSession.setInt(1, sessionId);
            createSession.setString(2, name);
            Instant now = Instant.now();
            Date created = new Date(now.toEpochMilli());
            createSession.setDate(3, created);
            createSession.executeUpdate();

            createParticipation.setInt(1, sessionId);
            createParticipation.setString(2, principal.email());
            createParticipation.executeUpdate();

            for (int itemId : itemIds) {
                createStudyItemPracticed.setInt(1, sessionId);
                createStudyItemPracticed.setInt(2, itemId);
                createStudyItemPracticed.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private int generateID(String table) {
        String query = "SELECT MAX(id) as last_id FROM " + table;
        try (
                Connection conn = db.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            if (!rs.next()) {
                throw new RuntimeException();
            }

            return rs.getInt("last_id") + 1;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<Folder> getFoldersForUser() {
        List<Folder> folders = new ArrayList<>();
        String sqlQueryString = """
                    SELECT id, name, parent_folder_id
                    FROM folders
                    WHERE account_email = ?
                """;

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) {
            stmt.setString(1, principal.email());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    folders.add(new Folder(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getObject("parent_folder_id") != null ? rs.getInt("parent_folder_id") : null));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return folders;
    }

    public List<StudyItem> getStudyItemsForUser() {
        List<StudyItem> studyItems = new ArrayList<>();
        String sqlQueryString = """
                SELECT id, folder_id, name, description
                FROM study_items
                WHERE folder_id IN (
                    SELECT id
                    FROM folders
                    WHERE account_email = ?
                )
                """;

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlQueryString)) {
            stmt.setString(1, principal.email());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    studyItems.add(new StudyItem(
                            rs.getInt("id"),
                            rs.getInt("folder_id"),
                            rs.getString("name"),
                            rs.getString("description")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return studyItems;
    }

    public void createStudyItem(int folderId, String name, String description) {
        try (
                Connection conn = db.getConnection();
                PreparedStatement createItem = conn
                        .prepareStatement("INSERT INTO STUDY_ITEMS VALUES (?, ?, ?, ?, ?)")) {
            int id = generateID("STUDY_ITEMS");
            createItem.setInt(1, id);
            createItem.setInt(2, folderId);
            createItem.setString(3, name);
            createItem.setString(4, description);
            Instant now = Instant.now();
            Date created = new Date(now.toEpochMilli());
            createItem.setDate(5, created);
            createItem.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
    }

    public StudyItem recomendStudyItem() {
        try (
                Connection conn = db.getConnection();
                CallableStatement call = conn.prepareCall("{CALL RECOMMEND_STUDY_ITEM(?, NULL, ?, 3, ?)}");
                PreparedStatement getItem = conn
                        .prepareStatement("SELECT folder_id, name, description FROM STUDY_ITEMS WHERE id = ?")) {

            call.setString(1, principal.email());
            call.setBoolean(2, true);
            call.registerOutParameter(3, Types.INTEGER);
            call.execute();
            int outputID = call.getInt(3);

            getItem.setInt(1, outputID);
            ResultSet rs = getItem.executeQuery();
            if (!rs.next()) {
                throw new RuntimeException("Unable to retrive study item");
            }
            String name = rs.getString("name");
            String description = rs.getString("description");
            int folderID = rs.getInt("folder_id");
            return new StudyItem(outputID, folderID, name, description);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
