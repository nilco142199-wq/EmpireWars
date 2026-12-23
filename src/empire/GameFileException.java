package empire;

/** שגיאה בקובץ משחק. [ניתן – אין לשנות] */
public class GameFileException extends Exception {
    private final int lineNumber;

    /**
     * @param lineNumber מספר השורה הבעייתית (השורה הראשונה בקובץ היא 1),
     *                   או 0 אם הבעיה אינה בשורה מסוימת (למשל מפתח חובה חסר)
     */
    public GameFileException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
