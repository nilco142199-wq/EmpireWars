# Empire Wars – פרויקט התחלה

פרויקט Java רגיל, בלי ספריות חיצוניות. צריך JDK 17 ומעלה.

## פתיחה ב-IntelliJ IDEA
1. File → Open → בוחרים את התיקייה `EmpireWars` (התיקייה שבה נמצא הקובץ הזה).
2. אם מופיעה הודעה "Project JDK is not defined" – לוחצים Setup SDK ובוחרים JDK 17 ומעלה.
3. אם התיקייה `src` לא כחולה: קליק ימני עליה → Mark Directory as → Sources Root.

## פתיחה ב-Eclipse
1. File → Import → General → Existing Projects into Workspace.
2. Select root directory → בוחרים את התיקייה `EmpireWars` → Finish.

## הרצת הבדיקות
פותחים את `src/tests/PublicTests.java` → קליק ימני → Run 'PublicTests.main()'.
כל בדיקה מודפסת כ-PASS או FAIL, ובסוף מופיע סיכום. בהתחלה כמעט הכול יהיה FAIL עם "not implemented yet" – זה תקין.

## הרצת המשחק
פותחים את `src/empire/Main.java` → Run.
**חשוב:** תיקיית ההרצה (Working directory) צריכה להיות תיקיית הפרויקט, כדי ש-`scenarios/standard.txt` יימצא.
זו ברירת המחדל ב-IntelliJ וב-Eclipse. אם הקובץ לא נמצא, הקלידו את הנתיב המלא שלו.

כשמתבקש קובץ תרחיש, לוחצים Enter כדי לבחור את `scenarios/standard.txt`, או מקלידים `scenarios/easy.txt` (נוח לבדיקות).
הקלידו `help` כדי לראות את כל הפקודות.

## מה יש בפרויקט
| קובץ | מה לעשות |
|---|---|
| `Unit`, `Villager`, `Swordsman`, `Gatherer`, `Attacker`, `GameException`, `GameFileException`, `Main` | ניתנים – לא לשנות |
| `Archer` | לממש (חלק א') |
| `UnitTree` | לממש (חלק ב') |
| `EventLog` | לממש (חלק ג') |
| `Game` – המתודות `recruit`, `attack`, `endTurn`, `raid` | לממש (חלק ד'). `gather` ו-`build` ניתנות כדוגמה |
| `GameFile` – `save` ו-`load` | לממש (חלק ה') |
| `tests/TestKit`, `tests/PublicTests` | ניתנים. מותר להוסיף בדיקות משלכם בקובץ חדש |
| `scenarios/*.txt` | תרחישים לדוגמה |
| `ANSWERS.md` | התשובות שלכם לשאלות |

כל מתודה שעליכם לממש זורקת כרגע `UnsupportedOperationException("TODO")`. מחליפים את השורה הזו במימוש.

## סדר עבודה מומלץ
Archer → UnitTree → EventLog → Game → GameFile. אחרי כל חלק מריצים את `PublicTests`.
