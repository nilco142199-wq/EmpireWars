package empire;

/** פעולה לא חוקית במשחק. פעולה שנכשלה לא משנה דבר ולא צורכת תור. [ניתן – אין לשנות] */
public class GameException extends Exception {
    public GameException(String message) {
        super(message);
    }
}
