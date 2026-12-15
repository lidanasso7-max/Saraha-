import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "saraha_data.txt";

    public static void main(String[] args) {
        SarahaSystem system = new SarahaSystem();
        system.loadFromFile(DATA_FILE);

        Scanner scanner = new Scanner(System.in);
        User currentUser = null;

        while (true) {
            if (currentUser == null) {
                System.out.println("\n1) Register  2) Login  0) Save & Exit");
                System.out.print("اختار: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        System.out.print("username: ");
                        String regUser = scanner.nextLine().trim();
                        System.out.print("password: ");
                        String regPass = scanner.nextLine().trim();
                        User created = system.register(regUser, regPass);
                        System.out.println(created != null ? "تم التسجيل (ID: " + created.id + ")" : "الاسم موجود");
                        break;
                    case "2":
                        System.out.print("username: ");
                        String logUser = scanner.nextLine().trim();
                        System.out.print("password: ");
                        String logPass = scanner.nextLine().trim();
                        currentUser = system.login(logUser, logPass);
                        System.out.println(currentUser != null ? "أهلاً " + currentUser.username : "بيانات غلط");
                        break;
                    case "0":
                        system.saveToFile(DATA_FILE);
                        return;
                    default:
                        System.out.println("اختيار غلط.");
                }
            } else {
                System.out.println("\n[" + currentUser.username + " | ID:" + currentUser.id + "]");
                System.out.println("1) Send  2) Undo  3) Search contact  4) Remove contact  5) Sort contacts");
                System.out.println("6) Sent  7) Received from  8) Add fav  9) Pop oldest fav  10) View favourites  0) Logout");
                System.out.print("اختار: ");
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            int receiverId = readInt(scanner, "receiver ID: ");
                            System.out.print("text: ");
                            system.sendMessage(currentUser, receiverId, scanner.nextLine());
                            break;
                        case "2":
                            system.undoLastSent(currentUser);
                            break;
                        case "3":
                            int id = readInt(scanner, "contact ID: ");
                            System.out.println(currentUser.findContactIndex(id) != -1 ? "FOUND" : "NOT FOUND");
                            break;
                        case "4":
                            currentUser.removeContact(readInt(scanner, "contact ID: "));
                            break;
                        case "5":
                            system.printSortedContacts(currentUser);
                            break;
                        case "6":
                            system.printSentMessages(currentUser);
                            break;
                        case "7":
                            system.printReceivedFrom(currentUser, readInt(scanner, "sender ID: "));
                            break;
                        case "8":
                            system.addFavorite(currentUser, readInt(scanner, "msg ID from received: "));
                            break;
                        case "9":
                            system.removeOldestFavorite(currentUser);
                            break;
                        case "10":
                            system.printFavorites(currentUser);
                            break;
                        case "0":
                            currentUser = null;
                            break;
                        default:
                            System.out.println("اختيار غلط.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("اكتب رقم صحيح.");
                }
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("اكتب رقم صحيح.");
            }
        }
    }
}