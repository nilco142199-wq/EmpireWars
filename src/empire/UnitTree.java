package empire;

import java.util.ArrayList;

/**
 * עץ חיפוש בינארי (BST) של יחידות, ממוין לפי מזהה (id). כל המזהים בתת-העץ
 * השמאלי קטנים מהצומת, וכל המזהים בתת-העץ הימני גדולים ממנו. insert, find,
 * remove, inOrder חייבות להיות רקורסיביות.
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
     *
     * @return true אם הוכנסה; false אם כבר יש בעץ יחידה עם אותו id (ואז העץ לא
     * משתנה)
     * @throws IllegalArgumentException אם unit הוא null
     */
    public boolean insert(Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("unit cannot be null");
        }
        if (find(unit.getId()) != null) {
            return false;
        }
        root = insert(root, unit);
        size++;
        return true;
    }

    private Node insert(Node node, Unit unit) {
        if (node == null) {
            return new Node(unit);
        }
        if (unit.getId() < node.unit.getId()) {
            node.left = insert(node.left, unit);
        } else {
            node.right = insert(node.right, unit);
        }
        return node;
    }

    /**
     * @return היחידה עם המזהה id, או null אם אין כזו
     */
    public Unit find(int id) {
        return find(root, id);
    }

    private Unit find(Node node, int id) {
        if (node == null) {
            return null;
        }
        if (id == node.unit.getId()) {
            return node.unit;
        }
        if (id < node.unit.getId()) {
            return find(node.left, id);
        }
        return find(node.right, id);
    }

    /**
     * מוחק את היחידה עם המזהה id. צומת עם שני ילדים מוחלף ביחידה בעלת המזהה
     * הקטן ביותר בתת-העץ הימני שלו.
     *
     * @return היחידה שנמחקה, או null אם לא נמצאה
     */
    public Unit remove(int id) {
        Unit removedUnit = find(id);
        if (removedUnit == null) {
            return null;
        }
        root = remove(root, id);
        size--;
        return removedUnit;
    }

    private Node remove(Node node, int id) {
        if (id < node.unit.getId()) {
            node.left = remove(node.left, id);
            return node;
        }
        if (id > node.unit.getId()) {
            node.right = remove(node.right, id);
            return node;
        }
        if (node.left == null) {
            return node.right;
        }
        if (node.right == null) {
            return node.left;
        }
        Node smallest = node.right;
        while (smallest.left != null) {
            smallest = smallest.left;
        }
        node.unit = smallest.unit;
        node.right = remove(node.right, smallest.unit.getId());
        return node;
    }

    /**
     * @return רשימה חדשה של כל היחידות בסדר עולה של id (סריקת inorder)
     */
    public ArrayList<Unit> inOrder() {
        ArrayList<Unit> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node node, ArrayList<Unit> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.unit);
        inOrder(node.right, result);
    }

    /**
     * @return המזהה הקטן ביותר בעץ, או 0 אם העץ ריק
     */
    public int minId() {
        if (isEmpty()) {
            return 0;
        }
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.unit.getId();
    }

    /**
     * @return המזהה הגדול ביותר בעץ, או 0 אם העץ ריק
     */
    public int maxId() {
        if (isEmpty()) {
            return 0;
        }
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.unit.getId();
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * [ניתן] המזהה שבשורש העץ, או 0 אם העץ ריק. משמש את הבדיקות.
     */
    public int getRootId() {
        return root == null ? 0 : root.unit.getId();
    }
}
