public class Message {
    public int id;
    public int senderId;
    public int receiverId;
    public String text;

    public Message(int id, int senderId, int receiverId, String text) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
    }
}