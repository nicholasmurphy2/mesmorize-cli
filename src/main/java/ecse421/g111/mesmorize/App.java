package ecse421.g111.mesmorize;

import java.util.List;
import java.util.Scanner;

public class App {

    private final PropertyManager resourceManager;
    private final API api;

    public static void main(String[] args) {
        App app = new App();
        app.run();
    }

    public App() {
        this.resourceManager = new PropertyManager();
        this.api = new API(new Database(resourceManager));
    }

    void run() {
        Scanner scanner = new Scanner(System.in);
        Menu menu = new Menu(scanner);
        outer: while (true) {
            Account principal = this.api.principal();
            if (principal == null) {
                Credentials creds = menu.login();
                principal = api.login(creds);
                if (principal != null) {
                    System.out.println("Account: " + principal.email());
                } else {
                    System.out.println("Account does not exist or password is invalid");
                    continue;
                }
            }

            int option = menu.prompt();
            switch (option) {
                case 1:
                    List<String> emails = api.allEmails();
                    for (String email : emails) {
                        System.out.println(email);
                    }
                    break;
                case 2:
                    //TODO: SEE AVAILABLE FOLDERS
                    int itemId = menu.promptId("Enter item ID: ");
                    int editItemOption = menu.promptEditItem();
                    switch (editItemOption) {
                        case 1:
                            api.deleteItem(itemId);
                            break;
                        case 2:
                            String newName = menu.promptString("Enter new name: ");
                            api.editItemName(itemId, newName);
                            break;
                        case 3:
                            String newDescription = menu.promptString("Enter new description: ");
                            api.editItemDescription(itemId, newDescription);
                            break;
                        case 4:
                            break;
                        default:
                            System.out.println("Invalid option " + editItemOption);
                            break;
                    }
                    break;
                case 3:
                    //TODO: SEE AVAILABLE FOLDERS
                    int folderId = menu.promptId("Enter folder ID: ");
                    String keyword = menu.promptString("Enter search keyword: ");
            
                    List<StudyItem> items = api.searchStudyItems(folderId, keyword);
                    if (items.isEmpty()) {
                        System.out.println("No study items found.");
                    } else {
                        System.out.println("Study Items:");
                        for (StudyItem item : items) {
                            System.out.println(item.toString());
                        }
                    }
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

        scanner.close();

        // terminate any hanging connections
        System.exit(0);
    }

}
