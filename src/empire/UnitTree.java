package empire;

import java.util.ArrayList;

/**
 * עץ חיפוש בינארי (BST) של יחידות, ממוין לפי מזהה (id).
 * כל המזהים בתת-העץ השמאלי קטנים מהצומת, וכל המזהים בתת-העץ הימני גדולים ממנו.
 * insert, find, remove, inOrder חייבות להיות רקורסיביות.
 */
public class UnitTree {

    private static class Node {
        Unit unit;
        Node left;
        Node right;

        Node(Unit unit) {
            this.unit = unit;
        }
    }

    private Node root;
    private int size;

    /**
     * מכניס יחידה לעץ.
     * @return true אם הוכנסה; false אם כבר יש בעץ יחידה עם אותו id (ואז העץ לא משתנה)
     * @throws IllegalArgumentException אם unit הוא null
     */
    public boolean insert(Unit unit) {
        // TODO: recursive. Use a private helper: private Node insert(Node node, Unit unit)
        throw new UnsupportedOperationException("TODO");
    }

    /** @return היחידה עם המזהה id, או null אם אין כזו */
    public Unit find(int id) {
        // TODO: recursive. Use a private helper: private Unit find(Node node, int id)
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * מוחק את היחידה עם המזהה id.
     * צומת עם שני ילדים מוחלף ביחידה בעלת המזהה הקטן ביותר בתת-העץ הימני שלו.
     * @return היחידה שנמחקה, או null אם לא נמצאה
     */
    public Unit remove(int id) {
        // TODO: recursive. Handle 0, 1 and 2 children. Do not forget size
        throw new UnsupportedOperationException("TODO");
    }

    /** @return רשימה חדשה של כל היחידות בסדר עולה של id (סריקת inorder) */
    public ArrayList<Unit> inOrder() {
        // TODO: recursive: left subtree, node, right subtree
        throw new UnsupportedOperationException("TODO");
    }

    /** @return המזהה הקטן ביותר בעץ, או 0 אם העץ ריק */
    public int minId() {
        // TODO: go left as far as possible
        throw new UnsupportedOperationException("TODO");
    }

    /** @return המזהה הגדול ביותר בעץ, או 0 אם העץ ריק */
    public int maxId() {
        // TODO: go right as far as possible
        throw new UnsupportedOperationException("TODO");
    }

    public int size() {
        throw new UnsupportedOperationException("TODO");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("TODO");
    }

    /** [ניתן] המזהה שבשורש העץ, או 0 אם העץ ריק. משמש את הבדיקות. */
    public int getRootId() {
        return root == null ? 0 : root.unit.getId();
    }
}
