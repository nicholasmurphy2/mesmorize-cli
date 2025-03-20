package ecse421.g111.mesmorize;

import java.io.Console;
import java.util.Scanner;

public class Menu {

    private final Scanner scanner;
    private final Console console;

    private static final String menu = new StringBuilder()
            .append("----------- MENU -----------\n")
            .append("(1) View All Account Emails\n")
            .append("(2) Edit Item\n")
            .append("(3) Search Item in Folder\n")
            .append("(6) Logout\n")
            .append("(7) Exit\n")
            .append("----------------------------\n")
            .toString();

    private static final String editItemMenu = new StringBuilder()
            .append("--------- EDIT ITEM ---------\n")
            .append("(1) Delete Item\n")
            .append("(2) Edit Item Name\n")
            .append("(3) Edit Item Description\n")
            .append("(4) Return to Main Menu\n")
            .append("-----------------------------\n")
            .toString();

    public Menu(Scanner scanner) {
        this.scanner = scanner;
        this.console = System.console();
        if (this.console == null) {
            throw new RuntimeException("Console is not available.");
        }
    }

    public int prompt() {
        System.out.println(menu);
        System.out.print("Option: ");
        int option = scanner.nextInt();
        scanner.nextLine();
        return option;
    }

    public int promptEditItem() {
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
        String password = new String(console.readPassword());
        // String password = scanner.next();
        return new Credentials(email, password);
    }

    public int promptId(String prompt) {
        System.out.print(prompt);
        int id = scanner.nextInt();
        scanner.nextLine();
        return id;
    }

    public String promptString(String prompt) {
        System.out.print(prompt);
        String str = scanner.nextLine();
        System.out.println();
        return str;
    }
}
