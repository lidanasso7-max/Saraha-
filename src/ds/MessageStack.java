package ds;

public class MessageStack {
    private Object[] data; // نخزن Message بدون استيراد Collections
    private int top = -1;

    public MessageStack(int cap) {
        data = new Object[cap];
    }

    public void push(Object m) {
        if (top + 1 == data.length) resize();
        data[++top] = m;
    }

    public Object pop() {
        if (isEmpty()) return null;
        Object m = data[top];
        data[top--] = null;
        return m;
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    public Object getAt(int index) {
        return data[index];
    }

    private void resize() {
        Object[] next = new Object[data.length * 2];
        for (int i = 0; i <= top; i++) next[i] = data[i];
        data = next;
    }
}