package ecse421.g111.mesmorize;

import java.util.Scanner;

public class Menu {

    private final Scanner scanner;

    private static final String menu = new StringBuilder()
            .append("----------- MENU -----------\n")
            .append("(1) View All Account Emails\n")
            .append("(2) Print hello world\n")
            .append("(3) Exit\n")
            .append("----------------------------\n")
            .toString();

    public Menu(Scanner scanner) {
        this.scanner = scanner;
    }

    public int prompt() {
        System.out.println(menu);
        System.out.print("Option: ");
        int option = scanner.nextInt();
        System.out.println();
        return option;
    }
}
