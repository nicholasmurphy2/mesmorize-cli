package ecse421.g111.mesmorize;

/**
 * Hello world!
 *
 */
public class App {

    private final ResourceManager resourceManager;
    private final Database db;

    public static void main(String[] args) {
        App app = new App();
        app.db.test();
    }

    public App() {
        this.resourceManager = new ResourceManager();
        String url = this.resourceManager.getProperty("database.url");
        String username = this.resourceManager.getProperty("database.username");
        String password = this.resourceManager.getProperty("database.password");
        this.db = new Database(url, username, password);
    }

}
