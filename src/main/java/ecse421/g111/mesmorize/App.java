package ecse421.g111.mesmorize;

import java.util.List;
import java.util.Scanner;

public class App {

    private final PropertyManager resourceManager;
    private final API api;
    private final Prompt prompt;

    public static void main(String[] args) {
        App app = new App();
        app.run();
    }

    public App() {
        this.resourceManager = new PropertyManager();
        this.api = new API(new Database(resourceManager));
        Scanner scanner = new Scanner(System.in);
        this.prompt = new Prompt(scanner);
    }

    void run() {
        outer: while (true) {
            Account principal = handleLogin();
            if (principal == null) {
                continue;
            }

            int option = prompt.menu();
            switch (option) {
                case 1:
                    handleCreateStudyItem();
                    break;
                case 2:
                    handleEditItem();
                    break;
                case 3:
                    handleSearchItems();
                    break;
                case 4:
                    handleCreatePracticeSession();
                    break;
                case 5:
                    handleStudyItemRecommendation();
                    break;
                case 6:
                    System.out.println("Logging out...");
                    api.logout();
                    break;
                case 7:
                    System.out.println("Exiting. Thank you.");
                    break outer;
                default:
                    System.out.println("Invalid option " + option);
                    break;
            }

            System.out.println();
        }

        prompt.close();

        // terminate any hanging connections
        System.exit(0);
    }

    Account handleLogin() {
        Account principal = this.api.principal();
        if (principal == null) {
            Credentials creds = prompt.login();
            principal = api.login(creds);
            if (principal != null) {
                System.out.println("Account: " + principal.email());
                return principal;
            } else {
                System.out.println("Account does not exist or password is invalid");
            }
        }
        return principal;
    }

    void handleEditItem() {
        Tree tree = new Tree(api, true);
        tree.printTree();
        int itemId = prompt.id("Enter item ID: ");
        int editItemOption = prompt.editMenu();
        switch (editItemOption) {
            case 1:
                api.deleteItem(itemId);
                break;
            case 2:
                String newName = prompt.string("Enter new name: ");
                api.editItemName(itemId, newName);
                break;
            case 3:
                String newDescription = prompt.string("Enter new description: ");
                api.editItemDescription(itemId, newDescription);
                break;
            case 4:
                break;
            default:
                System.out.println("Invalid option " + editItemOption);
                break;
        }
    }

    void handleSearchItems() {
        Tree tree = new Tree(api, false);
        tree.printTree();
        int folderId = prompt.id("Enter folder ID: ");
        String keyword = prompt.string("Enter search keyword: ");

        List<StudyItem> items = api.searchStudyItems(folderId, keyword);
        if (items.isEmpty()) {
            System.out.println("No study items found.");
        } else {
            System.out.println("Study Items:");
            for (StudyItem item : items) {
                System.out.println(item.toString());
            }
        }
    }

    void handleCreatePracticeSession() {
        Tree tree = new Tree(api, true);
        tree.printTree();
        int itemId = prompt.id("Study Item ID: ");
        String name = prompt.string("Session name: ");
        api.createSession(name, List.of(itemId));
        System.out.println("Successfully created practice session " + name);
    }

    void handleCreateStudyItem() {
        String name = prompt.string("Name: ");
        String description = prompt.string("Description: ");
        new Tree(api, false).printTree();
        int folderId = prompt.id("Folder ID: ");
        api.createStudyItem(folderId, name, description);
        System.out.println("Successfully created study item " + name);
    }

    void handleStudyItemRecommendation() {
        StudyItem item = api.recomendStudyItem();
        if (item == null) {
            System.out.println("No study items found.");
        } else {
            System.out.println(item.toString());
        }
    }
}
