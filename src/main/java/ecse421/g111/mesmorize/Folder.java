package ecse421.g111.mesmorize;

public class Folder {
    private final int id;
    private final String name;
    private final Integer parentId;

    public Folder(int id, String name, Integer parentId) {
        this.id = id;
        this.name = name;
        this.parentId = parentId;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public Integer getParentId() {
        return this.parentId;
    }
}