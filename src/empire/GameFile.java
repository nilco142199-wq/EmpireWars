package empire;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/** שמירה וטעינה של משחק בקובץ טקסט. */
public class GameFile {

    /**
     * שומר את המשחק לקובץ path (קובץ קיים נדרס), בפורמט המדויק שבמסמך:
     * שורת הערה, TURN, MAX_TURNS, FOOD, WOOD, GOLD, ENEMY_HP,
     * BUILDING BARRACKS ו/או BUILDING BLACKSMITH (רק אם נבנו, בסדר הזה),
     * ואז שורת UNIT לכל יחידה בסדר עולה של id.
     */
    public static void save(Game game, String path) throws IOException {
        // TODO: use PrintWriter + FileWriter inside try-with-resources
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * טוען משחק מקובץ. יומן האירועים של המשחק החדש ריק.
     * @throws IOException אם אי אפשר לקרוא את הקובץ (למשל הוא לא קיים)
     * @throws GameFileException אם הקובץ לא תקין (ראו את רשימת השגיאות במסמך)
     */
    public static Game load(String path) throws IOException, GameFileException {
        // TODO: use BufferedReader + FileReader inside try-with-resources
        // TODO: count line numbers from 1, skip blank lines and lines that start with #
        // TODO: use the helpers requireParts and parseNumber below
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- מתודות עזר [ניתן] ----------

    /** בודק שבשורה יש בדיוק expected מילים. */
    private static void requireParts(String[] parts, int expected, int lineNumber)
            throws GameFileException {
        if (parts.length != expected) {
            throw new GameFileException(lineNumber,
                    "expected " + expected + " words but found " + parts.length);
        }
    }

    /** ממיר מחרוזת למספר שלם שהוא לפחות min. */
    private static int parseNumber(String text, int min, int lineNumber)
            throws GameFileException {
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new GameFileException(lineNumber, "not a number: " + text);
        }
        if (value < min) {
            throw new GameFileException(lineNumber, "value must be at least " + min + ": " + text);
        }
        return value;
    }
}
