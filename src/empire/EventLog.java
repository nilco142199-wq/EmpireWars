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
        // TODO: add at the end, using tail
        throw new UnsupportedOperationException("TODO");
    }

    public int size() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return האירוע במקום index (הראשון הוא 0)
     * @throws IndexOutOfBoundsException אם index אינו בין 0 ל-size()-1
     */
    public String get(int index) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return רשימה חדשה עם n האירועים האחרונים, מהישן לחדש.
     *         אם n גדול מ-size() – כל האירועים. אם n קטן או שווה ל-0 – רשימה ריקה.
     */
    public ArrayList<String> getLast(int n) {
        throw new UnsupportedOperationException("TODO");
    }
}
