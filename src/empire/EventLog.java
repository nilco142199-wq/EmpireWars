package empire;

import java.util.ArrayList;

/**
 * יומן האירועים של המשחק: רשימה מקושרת חד-כיוונית של מחרוזות, לפי סדר הוספה.
 * אסור להשתמש ב-java.util.LinkedList או בכל אוסף אחר כדי לשמור את האירועים.
 */
public class EventLog {

    private static class Node {
        String text;
        Node next;

        Node(String text) {
            this.text = text;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * מוסיף אירוע לסוף היומן, ב-O(1).
     * @throws IllegalArgumentException אם event הוא null
     */
    public void add(String event) {
        if (event == null) {
            throw new IllegalArgumentException("event cannot be null");
        }
        Node newNode = new Node(event);
        if (head == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
        size++;
    }

    public int size() {
        return size;
    }

    /**
     * @return האירוע במקום index (הראשון הוא 0)
     * @throws IndexOutOfBoundsException אם index אינו בין 0 ל-size()-1
     */
    public String get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("bad index: " + index);
        }
        Node current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.text;
    }

    /**
     * @return רשימה חדשה עם n האירועים האחרונים, מהישן לחדש.
     *         אם n גדול מ-size() – כל האירועים. אם n קטן או שווה ל-0 – רשימה ריקה.
     */
    public ArrayList<String> getLast(int n) {
        ArrayList<String> result = new ArrayList<>();
        if (n <= 0) {
            return result;
        }
        int skip = size - n;
        Node current = head;
        for (int i = 0; i < size; i++) {
            if (i >= skip) {
                result.add(current.text);
            }
            current = current.next;
        }
        return result;
    }
}
