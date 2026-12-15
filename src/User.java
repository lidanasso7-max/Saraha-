import ds.MessageQueue;
import ds.MessageStack;

public class User {
    public int id;
    public String username;
    public String password;

    public ContactEntry[] contacts = new ContactEntry[10];
    public int contactsCount = 0;

    public Message[] received = new Message[20];
    public int receivedCount = 0;

    public MessageStack sentStack = new MessageStack(20);
    public MessageQueue favorites = new MessageQueue(20);

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public void addOrIncContact(int senderId) {
        for (int i = 0; i < contactsCount; i++) {
            if (contacts[i].userId == senderId) {
                contacts[i].messageCount++;
                return;
            }
        }
        if (contactsCount == contacts.length) {
            ContactEntry[] next = new ContactEntry[contacts.length * 2];
            for (int i = 0; i < contactsCount; i++) next[i] = contacts[i];
            contacts = next;
        }
        contacts[contactsCount++] = new ContactEntry(senderId);
    }

    public int findContactIndex(int userId) {
        for (int i = 0; i < contactsCount; i++) {
            if (contacts[i].userId == userId) return i;
        }
        return -1;
    }

    public void removeContact(int userId) {
        int idx = findContactIndex(userId);
        if (idx == -1) return;
        for (int i = idx; i < contactsCount - 1; i++) {
            contacts[i] = contacts[i + 1];
        }
        contacts[--contactsCount] = null;
    }

    public void addReceived(Message m) {
        if (receivedCount == received.length) {
            Message[] next = new Message[received.length * 2];
            for (int i = 0; i < receivedCount; i++) next[i] = received[i];
            received = next;
        }
        received[receivedCount++] = m;
    }
}