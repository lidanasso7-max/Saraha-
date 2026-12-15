import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String filePath = "saraha_data.txt";
        SarahaSystem sys = new SarahaSystem();
        sys.loadFromFile(filePath);

        Scanner sc = new Scanner(System.in);
        User current = null;

        while (true) {
            if (current == null) {
                System.out.println("\n1) Register  2) Login  0) Save & Exit");
                String c = sc.nextLine().trim();
                if (c.equals("1")) {
                    System.out.print("username: ");
                    String u = sc.nextLine().trim();
                    System.out.print("password: ");
                    String p = sc.nextLine().trim();
                    User created = sys.register(u, p);
                    System.out.println(created != null ? "تم التسجيل (ID: " + created.id + ")" : "الاسم موجود");
                } else if (c.equals("2")) {
                    System.out.print("username: ");
                    String u = sc.nextLine().trim();
                    System.out.print("password: ");
                    String p = sc.nextLine().trim();
                    current = sys.login(u, p);
                    System.out.println(current != null ? "أهلاً " + current.username : "بيانات غلط");
                } else if (c.equals("0")) {
                    sys.saveToFile(filePath);
                    break;
                }
            } else {
                System.out.println("\n[" + current.username + " | ID:" + current.id + "]");
                System.out.println("1) Send msg  2) Undo last sent  3) Search contact  4) Remove contact");
                System.out.println("5) Contacts sorted  6) Sent (latest->oldest)  7) Received from contact");
                System.out.println("8) Add fav  9) Remove oldest fav  10) View favs  0) Logout");
                String c = sc.nextLine().trim();

                switch (c) {
                    case "1":
                        System.out.print("receiver ID: ");
                        int rId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("text: ");
                        sys.sendMessage(current, rId, sc.nextLine());
                        break;
                    case "2":
                        sys.undoLastSent(current);
                        break;
                    case "3":
                        System.out.print("contact ID: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(current.findContactIndex(id) != -1 ? "FOUND" : "NOT FOUND");
                        break;
                    case "4":
                        System.out.print("contact ID: ");
                        current.removeContact(Integer.parseInt(sc.nextLine().trim()));
                        break;
                    case "5":
                        ContactEntry[] copy = new ContactEntry[current.contactsCount];
                        for (int i = 0; i < current.contactsCount; i++) copy[i] = current.contacts[i];
                        for (int i = 0; i < copy.length; i++) {
                            for (int j = i + 1; j < copy.length; j++) {
                                if (copy[j].messageCount > copy[i].messageCount) {
                                    ContactEntry tmp = copy[i];
                                    copy[i] = copy[j];
                                    copy[j] = tmp;
                                }
                            }
                        }
                        for (ContactEntry e : copy) {
                            System.out.println("ID " + e.userId + " -> msgs: " + e.messageCount);
                        }
                        break;
                    case "6":
                        for (int i = current.sentStack.size() - 1; i >= 0; i--) {
                            Message m = (Message) current.sentStack.getAt(i);
                            System.out.println("#" + m.id + " to " + m.receiverId + ": " + m.text);
                        }
                        break;
                    case "7":
                        System.out.print("sender ID: ");
                        int sId = Integer.parseInt(sc.nextLine().trim());
                        for (int i = 0; i < current.receivedCount; i++) {
                            Message m = current.received[i];
                            if (m.senderId == sId) System.out.println("#" + m.id + ": " + m.text);
                        }
                        break;
                    case "8":
                        System.out.print("msg ID from received: ");
                        int msgId = Integer.parseInt(sc.nextLine().trim());
                        for (int i = 0; i < current.receivedCount; i++) {
                            if (current.received[i].id == msgId) {
                                current.favorites.enqueue(current.received[i]);
                                System.out.println("اتضاف للمفضلة.");
                                break;
                            }
                        }
                        break;
                    case "9":
                        Message removed = (Message) current.favorites.dequeue();
                        System.out.println(removed != null ? "اتشالت الأقدم: #" + removed.id : "المفضلة فاضية");
                        break;
                    case "10":
                        for (int i = 0; i < current.favorites.size(); i++) {
                            Message m = (Message) current.favorites.getAtOffset(i);
                            System.out.println("#" + m.id + ": " + m.text);
                        }
                        break;
                    case "0":
                        current = null;
                        break;
                }
            }
        }
    }
}