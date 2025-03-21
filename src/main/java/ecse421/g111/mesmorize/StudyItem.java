package ecse421.g111.mesmorize;

public class StudyItem {
    private final int id;
    private final int folderId;
    private final String name;
    private final String description;

    public StudyItem(int id, int folderId, String name, String description) {
        this.id = id;
        this.folderId = folderId;
        this.name = name;
        this.description = description;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Folder ID: %d | Name: %s | Description: %s",
                id, folderId, name, description);
    }

    public int getId() {
        return this.id;
    }

    public int getFolderId() {
        return this.folderId;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }
}

