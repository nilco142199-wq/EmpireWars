package empire;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/** שמירה וטעינה של משחק בקובץ טקסט. */
public class GameFile {

    private static final int MISSING = -1;

    /**
     * שומר את המשחק לקובץ path (קובץ קיים נדרס), בפורמט המדויק שבמסמך:
     * שורת הערה, TURN, MAX_TURNS, FOOD, WOOD, GOLD, ENEMY_HP,
     * BUILDING BARRACKS ו/או BUILDING BLACKSMITH (רק אם נבנו, בסדר הזה),
     * ואז שורת UNIT לכל יחידה בסדר עולה של id.
     */
    public static void save(Game game, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.println("# Empire Wars save file");
            out.println("TURN " + game.getTurn());
            out.println("MAX_TURNS " + game.getMaxTurns());
            out.println("FOOD " + game.getFood());
            out.println("WOOD " + game.getWood());
            out.println("GOLD " + game.getGold());
            out.println("ENEMY_HP " + game.getEnemyHp());
            if (game.hasBarracks()) {
                out.println("BUILDING BARRACKS");
            }
            if (game.hasBlacksmith()) {
                out.println("BUILDING BLACKSMITH");
            }
            for (Unit unit : game.getUnits().inOrder()) {
                out.println("UNIT " + unit.getId() + " " + unit.getType());
            }
        }
    }

    /**
     * טוען משחק מקובץ. יומן האירועים של המשחק החדש ריק.
     * @throws IOException אם אי אפשר לקרוא את הקובץ (למשל הוא לא קיים)
     * @throws GameFileException אם הקובץ לא תקין (ראו את רשימת השגיאות במסמך)
     */
    public static Game load(String path) throws IOException, GameFileException {
        int turn = MISSING;
        int maxTurns = MISSING;
        int food = MISSING;
        int wood = MISSING;
        int gold = MISSING;
        int enemyHp = MISSING;
        boolean hasBarracks = false;
        boolean hasBlacksmith = false;
        UnitTree seenUnits = new UnitTree();
        ArrayList<Unit> units = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            int lineNumber = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\s+");
                switch (parts[0]) {
                    case "TURN":
                        turn = readValue(turn, parts, 0, lineNumber);
                        break;
                    case "MAX_TURNS":
                        maxTurns = readValue(maxTurns, parts, 1, lineNumber);
                        break;
                    case "FOOD":
                        food = readValue(food, parts, 0, lineNumber);
                        break;
                    case "WOOD":
                        wood = readValue(wood, parts, 0, lineNumber);
                        break;
                    case "GOLD":
                        gold = readValue(gold, parts, 0, lineNumber);
                        break;
                    case "ENEMY_HP":
                        enemyHp = readValue(enemyHp, parts, 0, lineNumber);
                        break;
                    case "BUILDING":
                        requireParts(parts, 2, lineNumber);
                        if (parts[1].equals("BARRACKS") && !hasBarracks) {
                            hasBarracks = true;
                        } else if (parts[1].equals("BLACKSMITH") && !hasBlacksmith) {
                            hasBlacksmith = true;
                        } else {
                            throw new GameFileException(lineNumber, "unknown or duplicate building: " + parts[1]);
                        }
                        break;
                    case "UNIT":
                        Unit unit = readUnit(parts, lineNumber);
                        if (!seenUnits.insert(unit)) {
                            throw new GameFileException(lineNumber, "duplicate unit id: " + unit.getId());
                        }
                        units.add(unit);
                        break;
                    default:
                        throw new GameFileException(lineNumber, "unknown key: " + parts[0]);
                }
            }
        }

        if (turn == MISSING || maxTurns == MISSING || food == MISSING
                || wood == MISSING || gold == MISSING || enemyHp == MISSING) {
            throw new GameFileException(0, "missing required key");
        }
        Game game = new Game(turn, maxTurns, food, wood, gold, enemyHp, hasBarracks, hasBlacksmith);
        for (Unit unit : units) {
            game.getUnits().insert(unit);
        }
        return game;
    }

    private static int readValue(int current, String[] parts, int min, int lineNumber)
            throws GameFileException {
        if (current != MISSING) {
            throw new GameFileException(lineNumber, "duplicate key: " + parts[0]);
        }
        requireParts(parts, 2, lineNumber);
        return parseNumber(parts[1], min, lineNumber);
    }

    private static Unit readUnit(String[] parts, int lineNumber) throws GameFileException {
        requireParts(parts, 3, lineNumber);
        int id = parseNumber(parts[1], 1, lineNumber);
        Unit unit = Unit.create(parts[2], id);
        if (unit == null || !unit.getType().equals(parts[2])) {
            throw new GameFileException(lineNumber, "unknown unit type: " + parts[2]);
        }
        return unit;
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
