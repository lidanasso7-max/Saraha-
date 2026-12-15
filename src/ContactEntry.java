public class ContactEntry {
    public final int userId;
    public int messageCount;

    public ContactEntry(int userId) {
        this.userId = userId;
        this.messageCount = 1;
    }
}