package ds;

public class MessageStack {
    private Object[] items;
    private int top = -1;

    public MessageStack(int initialCapacity) {
        this.items = new Object[initialCapacity];
    }

    public void push(Object item) {
        if (top + 1 == items.length) {
            items = grow(items);
        }
        items[++top] = item;
    }

    public Object pop() {
        if (isEmpty()) return null;
        Object item = items[top];
        items[top--] = null;
        return item;
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    public Object getAt(int index) {
        return items[index];
    }

    private Object[] grow(Object[] source) {
        Object[] next = new Object[source.length * 2];
        for (int i = 0; i < source.length; i++) {
            next[i] = source[i];
        }
        return next;
    }
}