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
                    System.out.println("Hello World!");
                    break;
                case 3:
                    System.out.println("Logging out...");
                    api.logout();
                    break;
                case 4:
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
