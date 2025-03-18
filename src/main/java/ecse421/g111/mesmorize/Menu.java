package ecse421.g111.mesmorize;

import java.io.Console;
import java.util.Scanner;

public class Menu {

    private final Scanner scanner;
    private final Console console;

    private static final String menu = new StringBuilder()
            .append("----------- MENU -----------\n")
            .append("(1) View All Account Emails\n")
            .append("(2) Print hello world\n")
            .append("(3) Logout\n")
            .append("(4) Exit\n")
            .append("----------------------------\n")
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
        System.out.println();
        return option;
    }

    public Credentials login() {
        System.out.print("Email: ");
        String email = scanner.next();
        System.out.print("Password: ");
        String password = new String(console.readPassword());
        return new Credentials(email, password);
    }
}
