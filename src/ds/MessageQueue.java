package ds;

public class MessageQueue {
    private Object[] data;
    private int front = 0, rear = 0, count = 0;

    public MessageQueue(int cap) {
        data = new Object[cap];
    }

    public void enqueue(Object m) {
        if (count == data.length) resize();
        data[rear] = m;
        rear = (rear + 1) % data.length;
        count++;
    }

    public Object dequeue() {
        if (count == 0) return null;
        Object m = data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        count--;
        return m;
    }

    public int size() {
        return count;
    }

    public Object getAtOffset(int offset) {
        return data[(front + offset) % data.length];
    }

    private void resize() {
        Object[] next = new Object[data.length * 2];
        for (int i = 0; i < count; i++) {
            next[i] = data[(front + i) % data.length];
        }
        data = next;
        front = 0;
        rear = count;
    }
}