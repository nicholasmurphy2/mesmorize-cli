package ecse421.g111.mesmorize;

import java.io.Console;
import java.util.Scanner;

public class Prompt {

    private final Scanner scanner;
    private final Console console;

    private static final String menu = """
                ----------- MENU -----------
                (1) Create Study Item
                (2) Edit Item
                (3) Search Item in Folder
                (4) Create Practice Session
                (5) Get a Study Item Recommendation
                (6) Logout
                (7) Exit
                ----------------------------
            """;

    private static final String editItemMenu = """
                --------- EDIT ITEM ---------
                (1) Delete Item
                (2) Edit Item Name
                (3) Edit Item Description
                (4) Return to Main Menu
                -----------------------------
            """;

    public Prompt(Scanner scanner) {
        this.scanner = scanner;
        this.console = System.console();
        if (this.console == null) {
            throw new RuntimeException("Console is not available.");
        }
    }

    public void close() {
        this.scanner.close();
    }

    public int menu() {
        System.out.println(menu);
        System.out.print("Option: ");
        int option = scanner.nextInt();
        scanner.nextLine();
        return option;
    }

    public int editMenu() {
        System.out.println(editItemMenu);
        System.out.print("Option: ");
        int option = scanner.nextInt();
        scanner.nextLine();
        return option;
    }

    public Credentials login() {
        System.out.print("Email: ");
        String email = scanner.next();
        System.out.print("Password: ");
        // String password = new String(console.readPassword());
        String password = scanner.next();
        return new Credentials(email, password);
    }

    public int id(String prompt) {
        System.out.print(prompt);
        int id = scanner.nextInt();
        scanner.nextLine();
        return id;
    }

    public String string(String prompt) {
        System.out.print(prompt);
        String str = scanner.nextLine();
        System.out.println();
        return str;
    }
}
