import ds.MessageQueue;
import ds.MessageStack;

public class User {
    public final int id;
    public final String username;
    public final String password;

    public ContactEntry[] contacts = new ContactEntry[10];
    public int contactsCount = 0;

    public Message[] received = new Message[20];
    public int receivedCount = 0;

    public final MessageStack sentStack = new MessageStack(20);
    public final MessageQueue favorites = new MessageQueue(20);

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public void addOrIncContact(int senderId) {
        int index = findContactIndex(senderId);
        if (index != -1) {
            contacts[index].messageCount++;
            return;
        }
        if (contactsCount == contacts.length) {
            contacts = growContacts(contacts);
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
        int index = findContactIndex(userId);
        if (index == -1) return;
        for (int i = index; i < contactsCount - 1; i++) {
            contacts[i] = contacts[i + 1];
        }
        contacts[--contactsCount] = null;
    }

    public void addReceived(Message message) {
        if (receivedCount == received.length) {
            received = growMessages(received);
        }
        received[receivedCount++] = message;
    }

    public void removeReceivedById(int messageId) {
        for (int i = 0; i < receivedCount; i++) {
            if (received[i].id == messageId) {
                for (int j = i; j < receivedCount - 1; j++) {
                    received[j] = received[j + 1];
                }
                received[--receivedCount] = null;
                return;
            }
        }
    }

    public Message findReceivedById(int messageId) {
        for (int i = 0; i < receivedCount; i++) {
            if (received[i].id == messageId) return received[i];
        }
        return null;
    }

    private ContactEntry[] growContacts(ContactEntry[] source) {
        ContactEntry[] next = new ContactEntry[source.length * 2];
        for (int i = 0; i < source.length; i++) next[i] = source[i];
        return next;
    }

    private Message[] growMessages(Message[] source) {
        Message[] next = new Message[source.length * 2];
        for (int i = 0; i < source.length; i++) next[i] = source[i];
        return next;
    }
}