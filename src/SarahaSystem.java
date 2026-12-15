import java.io.*;

public class SarahaSystem {
    private User[] users = new User[20];
    private int userCount = 0;
    private int nextMsgId = 1;
    private int nextUserId = 1;

    public User findByUsername(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equalsIgnoreCase(username)) return users[i];
        }
        return null;
    }

    public User findById(int id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].id == id) return users[i];
        }
        return null;
    }

    public User register(String username, String password) {
        if (findByUsername(username) != null) return null;
        User user = new User(nextUserId++, username, password);
        addUser(user);
        return user;
    }

    public User login(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.password.equals(password)) return user;
        return null;
    }

    public void sendMessage(User sender, int receiverId, String text) {
        User receiver = findById(receiverId);
        if (receiver == null) {
            System.out.println("المستلم مش موجود.");
            return;
        }
        Message message = new Message(nextMsgId++, sender.id, receiver.id, text);
        sender.sentStack.push(message);
        receiver.addReceived(message);
        receiver.addOrIncContact(sender.id);
        System.out.println("اتسلمت بنجاح (ID: " + message.id + ").");
    }

    public void undoLastSent(User sender) {
        Message last = (Message) sender.sentStack.pop();
        if (last == null) {
            System.out.println("مفيش رسالة تتراجع عنها.");
            return;
        }
        User receiver = findById(last.receiverId);
        if (receiver != null) {
            receiver.removeReceivedById(last.id);
        }
        System.out.println("تم التراجع عن الرسالة #" + last.id);
    }

    public void printSortedContacts(User user) {
        ContactEntry[] copy = new ContactEntry[user.contactsCount];
        for (int i = 0; i < user.contactsCount; i++) copy[i] = user.contacts[i];

        for (int i = 0; i < copy.length; i++) {
            for (int j = i + 1; j < copy.length; j++) {
                if (copy[j].messageCount > copy[i].messageCount) {
                    ContactEntry temp = copy[i];
                    copy[i] = copy[j];
                    copy[j] = temp;
                }
            }
        }
        for (ContactEntry entry : copy) {
            System.out.println("ID " + entry.userId + " -> msgs: " + entry.messageCount);
        }
    }

    public void printSentMessages(User user) {
        for (int i = user.sentStack.size() - 1; i >= 0; i--) {
            Message message = (Message) user.sentStack.getAt(i);
            System.out.println("#" + message.id + " to " + message.receiverId + ": " + message.text);
        }
    }

    public void printReceivedFrom(User user, int senderId) {
        for (int i = 0; i < user.receivedCount; i++) {
            Message message = user.received[i];
            if (message.senderId == senderId) {
                System.out.println("#" + message.id + ": " + message.text);
            }
        }
    }

    public void addFavorite(User user, int messageId) {
        Message message = user.findReceivedById(messageId);
        if (message == null) {
            System.out.println("الرسالة مش موجودة في الوارد.");
            return;
        }
        user.favorites.enqueue(message);
        System.out.println("اتضاف للمفضلة.");
    }

    public void removeOldestFavorite(User user) {
        Message removed = (Message) user.favorites.dequeue();
        System.out.println(removed != null ? "اتشالت الأقدم: #" + removed.id : "المفضلة فاضية");
    }

    public void printFavorites(User user) {
        for (int i = 0; i < user.favorites.size(); i++) {
            Message message = (Message) user.favorites.getAtOffset(i);
            System.out.println("#" + message.id + ": " + message.text);
        }
    }

    public void loadFromFile(String path) {
        File file = new File(path);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseLine(line);
            }
        } catch (IOException e) {
            System.out.println("خطأ في القراءة: " + e.getMessage());
        }
    }

    public void saveToFile(String path) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            for (int i = 0; i < userCount; i++) {
                User user = users[i];
                writer.println("U|" + user.id + "|" + user.username + "|" + user.password);
            }
            for (int i = 0; i < userCount; i++) {
                User user = users[i];
                for (int j = 0; j < user.sentStack.size(); j++) {
                    Message m = (Message) user.sentStack.getAt(j);
                    writer.println("M|" + m.id + "|" + m.senderId + "|" + m.receiverId + "|" + m.text);
                }
            }
        } catch (IOException e) {
            System.out.println("خطأ في الحفظ: " + e.getMessage());
        }
    }

    private void parseLine(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length < 4) return;

        if ("U".equals(parts[0])) {
            int id = Integer.parseInt(parts[1]);
            addUser(new User(id, parts[2], parts[3]));
            if (id >= nextUserId) nextUserId = id + 1;
        } else if ("M".equals(parts[0]) && parts.length == 5) {
            int id = Integer.parseInt(parts[1]);
            int senderId = Integer.parseInt(parts[2]);
            int receiverId = Integer.parseInt(parts[3]);
            Message message = new Message(id, senderId, receiverId, parts[4]);

            User sender = findById(senderId);
            User receiver = findById(receiverId);
            if (sender != null) sender.sentStack.push(message);
            if (receiver != null) {
                receiver.addReceived(message);
                receiver.addOrIncContact(senderId);
            }
            if (id >= nextMsgId) nextMsgId = id + 1;
        }
    }

    private void addUser(User user) {
        if (userCount == users.length) {
            User[] next = new User[users.length * 2];
            for (int i = 0; i < userCount; i++) next[i] = users[i];
            users = next;
        }
        users[userCount++] = user;
    }
}