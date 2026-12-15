import java.io.*;

public class SarahaSystem {
    public User[] users = new User[20];
    public int userCount = 0;
    public int nextMsgId = 1;
    public int nextUserId = 1;

    public User findByUsername(String u) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equalsIgnoreCase(u)) return users[i];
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
        if (userCount == users.length) {
            User[] next = new User[users.length * 2];
            for (int i = 0; i < userCount; i++) next[i] = users[i];
            users = next;
        }
        User u = new User(nextUserId++, username, password);
        users[userCount++] = u;
        return u;
    }

    public User login(String username, String password) {
        User u = findByUsername(username);
        if (u != null && u.password.equals(password)) return u;
        return null;
    }

    public void sendMessage(User sender, int receiverId, String text) {
        User receiver = findById(receiverId);
        if (receiver == null) {
            System.out.println("المستلم مش موجود.");
            return;
        }
        Message m = new Message(nextMsgId++, sender.id, receiver.id, text);
        sender.sentStack.push(m);
        receiver.addReceived(m);
        receiver.addOrIncContact(sender.id);
        System.out.println("اتسلمت بنجاح (ID: " + m.id + ").");
    }

    public void undoLastSent(User sender) {
        Message last = (Message) sender.sentStack.pop();
        if (last == null) {
            System.out.println("مفيش رسالة تتراجع عنها.");
            return;
        }
        User receiver = findById(last.receiverId);
        if (receiver != null) {
            for (int i = 0; i < receiver.receivedCount; i++) {
                if (receiver.received[i].id == last.id) {
                    for (int j = i; j < receiver.receivedCount - 1; j++) {
                        receiver.received[j] = receiver.received[j + 1];
                    }
                    receiver.received[--receiver.receivedCount] = null;
                    break;
                }
            }
        }
        System.out.println("تم التراجع عن الرسالة #" + last.id);
    }

    public void loadFromFile(String path) {
        File f = new File(path);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", 4);
                if (p.length < 4) continue;
                if (p[0].equals("U")) {
                    int id = Integer.parseInt(p[1]);
                    User u = new User(id, p[2], p[3]);
                    if (userCount == users.length) {
                        User[] next = new User[users.length * 2];
                        for (int i = 0; i < userCount; i++) next[i] = users[i];
                        users = next;
                    }
                    users[userCount++] = u;
                    if (id >= nextUserId) nextUserId = id + 1;
                } else if (p[0].equals("M")) {
                    int id = Integer.parseInt(p[1]);
                    int sId = Integer.parseInt(p[2]);
                    String[] rAndTxt = p[3].split("\\|", 2);
                    int rId = Integer.parseInt(rAndTxt[0]);
                    String txt = rAndTxt.length > 1 ? rAndTxt[1] : "";
                    Message m = new Message(id, sId, rId, txt);
                    User s = findById(sId);
                    User r = findById(rId);
                    if (s != null) s.sentStack.push(m);
                    if (r != null) {
                        r.addReceived(m);
                        r.addOrIncContact(sId);
                    }
                    if (id >= nextMsgId) nextMsgId = id + 1;
                }
            }
        } catch (IOException e) {
            System.out.println("خطأ في القراءة: " + e.getMessage());
        }
    }

    public void saveToFile(String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (int i = 0; i < userCount; i++) {
                User u = users[i];
                pw.println("U|" + u.id + "|" + u.username + "|" + u.password);
            }
            for (int i = 0; i < userCount; i++) {
                User u = users[i];
                for (int j = 0; j < u.sentStack.size(); j++) {
                    Message m = (Message) u.sentStack.getAt(j);
                    pw.println("M|" + m.id + "|" + m.senderId + "|" + m.receiverId + "|" + m.text);
                }
            }
        } catch (IOException e) {
            System.out.println("خطأ في الحفظ: " + e.getMessage());
        }
    }
}