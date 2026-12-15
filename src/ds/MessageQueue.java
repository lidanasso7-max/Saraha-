package ds;

public class MessageQueue {
    private Object[] items;
    private int front = 0;
    private int rear = 0;
    private int count = 0;

    public MessageQueue(int initialCapacity) {
        this.items = new Object[initialCapacity];
    }

    public void enqueue(Object item) {
        if (count == items.length) {
            grow();
        }
        items[rear] = item;
        rear = (rear + 1) % items.length;
        count++;
    }

    public Object dequeue() {
        if (count == 0) return null;
        Object item = items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        count--;
        return item;
    }

    public int size() {
        return count;
    }

    public Object getAtOffset(int offset) {
        return items[(front + offset) % items.length];
    }

    private void grow() {
        Object[] next = new Object[items.length * 2];
        for (int i = 0; i < count; i++) {
            next[i] = items[(front + i) % items.length];
        }
        items = next;
        front = 0;
        rear = count;
    }
}