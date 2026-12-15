public class Message {
    public final int id;
    public final int senderId;
    public final int receiverId;
    public final String text;

    public Message(int id, int senderId, int receiverId, String text) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
    }
}