package tests;

import empire.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static tests.TestKit.*;

/**
 * הבדיקות הפומביות של המטלה. [ניתן]
 * הריצו את main (קליק ימני → Run). בהגשה נריץ גם בדיקות נוספות שלא פורסמו.
 */
public class PublicTests {

    public static void main(String[] args) {
        archerTests();
        unitTreeTests();
        eventLogTests();
        gameTests();
        fileTests();
        int failed = summary();
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- עזרים ----------

    static UnitTree treeOf(int... ids) {
        UnitTree t = new UnitTree();
        for (int id : ids) {
            t.insert(new Villager(id));
        }
        return t;
    }

    static String ids(List<Unit> units) {
        StringBuilder sb = new StringBuilder();
        for (Unit u : units) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(u.getId());
        }
        return sb.toString();
    }

    /** משחק ריק בתור 0 מתוך 30, עם המשאבים הנתונים, אויב עם 100 HP. */
    static Game game(int food, int wood, int gold, boolean barracks) {
        return new Game(0, 30, food, wood, gold, 100, barracks, false);
    }

    // ---------- חלק א': Archer ----------

    static void archerTests() {
        section("Part A - Archer");
        test("archer type, costs and attack", () -> {
            Archer a = new Archer(7);
            assertEquals("ARCHER", a.getType());
            assertEquals(0, a.getFoodCost());
            assertEquals(40, a.getWoodCost());
            assertEquals(30, a.getGoldCost());
            assertEquals(8, a.getAttackPower());
            assertEquals("ARCHER #7", a.toString());
        });
        test("archer is a Unit and an Attacker, not a Gatherer", () -> {
            Object a = new Archer(1);
            assertTrue(a instanceof Unit, "Archer extends Unit");
            assertTrue(a instanceof Attacker, "Archer implements Attacker");
            assertTrue(!(a instanceof Gatherer), "Archer is not a Gatherer");
        });
    }

    // ---------- חלק ב': UnitTree ----------

    static void unitTreeTests() {
        section("Part B - UnitTree (BST)");
        test("empty tree", () -> {
            UnitTree t = new UnitTree();
            assertTrue(t.isEmpty(), "new tree is empty");
            assertEquals(0, t.size());
            assertEquals(null, t.find(1));
            assertEquals(0, t.minId());
            assertEquals(0, t.maxId());
            assertEquals("", ids(t.inOrder()));
        });
        test("insert and find", () -> {
            UnitTree t = treeOf(50, 30, 70, 20, 40);
            assertEquals(5, t.size());
            assertEquals(50, t.getRootId());
            assertEquals(40, t.find(40).getId());
            assertEquals(null, t.find(45));
        });
        test("insert duplicate id returns false and changes nothing", () -> {
            UnitTree t = treeOf(50, 30);
            assertTrue(!t.insert(new Swordsman(30)), "duplicate rejected");
            assertEquals(2, t.size());
            assertEquals("VILLAGER", t.find(30).getType());
        });
        test("insert null throws IllegalArgumentException", () -> {
            assertThrows(IllegalArgumentException.class, () -> new UnitTree().insert(null));
        });
        test("inOrder returns ids in increasing order", () -> {
            UnitTree t = treeOf(50, 30, 70, 20, 40, 60, 80);
            assertEquals("20,30,40,50,60,70,80", ids(t.inOrder()));
        });
        test("minId and maxId", () -> {
            UnitTree t = treeOf(50, 30, 70, 20, 80);
            assertEquals(20, t.minId());
            assertEquals(80, t.maxId());
        });
        test("remove a leaf (0 children)", () -> {
            UnitTree t = treeOf(50, 30, 70, 20);
            assertEquals(20, t.remove(20).getId());
            assertEquals("30,50,70", ids(t.inOrder()));
            assertEquals(3, t.size());
        });
        test("remove a node with 1 child", () -> {
            UnitTree t = treeOf(50, 30, 70, 20);
            assertEquals(30, t.remove(30).getId());
            assertEquals("20,50,70", ids(t.inOrder()));
            assertEquals(20, t.find(20).getId());
        });
        test("remove a node with 2 children uses the smallest id on the right", () -> {
            UnitTree t = treeOf(50, 30, 70, 60, 80, 65);
            assertEquals(50, t.remove(50).getId());
            assertEquals(60, t.getRootId());
            assertEquals("30,60,65,70,80", ids(t.inOrder()));
        });
        test("remove missing id returns null", () -> {
            UnitTree t = treeOf(50, 30);
            assertEquals(null, t.remove(99));
            assertEquals(2, t.size());
        });
    }

    // ---------- חלק ג': EventLog ----------

    static void eventLogTests() {
        section("Part C - EventLog (linked list)");
        test("add, size and get keep the order", () -> {
            EventLog log = new EventLog();
            assertEquals(0, log.size());
            log.add("a");
            log.add("b");
            log.add("c");
            assertEquals(3, log.size());
            assertEquals("a", log.get(0));
            assertEquals("c", log.get(2));
        });
        test("get with a bad index throws IndexOutOfBoundsException", () -> {
            EventLog log = new EventLog();
            log.add("a");
            assertThrows(IndexOutOfBoundsException.class, () -> log.get(1));
            assertThrows(IndexOutOfBoundsException.class, () -> log.get(-1));
        });
        test("getLast returns the newest n, oldest first", () -> {
            EventLog log = new EventLog();
            for (String s : new String[]{"a", "b", "c", "d"}) {
                log.add(s);
            }
            assertEquals(List.of("c", "d"), log.getLast(2));
            assertEquals(List.of("a", "b", "c", "d"), log.getLast(10));
            assertEquals(new ArrayList<String>(), log.getLast(0));
        });
        test("add null throws IllegalArgumentException", () -> {
            assertThrows(IllegalArgumentException.class, () -> new EventLog().add(null));
        });
    }

    // ---------- חלק ד': Game ----------

    static void gameTests() {
        section("Part D - Game");
        test("recruit villager: id, cost, turn and log", () -> {
            Game g = game(100, 0, 0, false);
            g.getUnits().insert(new Villager(4));
            Unit u = g.recruit("villager");
            assertEquals(5, u.getId());
            assertEquals("VILLAGER", u.getType());
            assertEquals(50, g.getFood());
            assertEquals(1, g.getTurn());
            assertEquals(2, g.getUnits().size());
            assertEquals("Turn 1: recruited VILLAGER #5", g.getLog().get(0));
        });
        test("first unit in an empty kingdom gets id 1", () -> {
            Game g = game(100, 0, 0, false);
            assertEquals(1, g.recruit("VILLAGER").getId());
        });
        test("recruit archer uses wood and gold", () -> {
            Game g = game(0, 50, 40, true);
            g.recruit("ARCHER");
            assertEquals(10, g.getWood());
            assertEquals(10, g.getGold());
        });
        test("recruit soldier without barracks fails and changes nothing", () -> {
            Game g = game(500, 500, 500, false);
            assertThrows(GameException.class, () -> g.recruit("swordsman"));
            assertEquals(0, g.getTurn());
            assertEquals(500, g.getFood());
            assertEquals(0, g.getLog().size());
        });
        test("recruit without enough resources fails", () -> {
            Game g = game(59, 0, 100, true);
            assertThrows(GameException.class, () -> g.recruit("swordsman"));
            assertEquals(0, g.getUnits().size());
        });
        test("recruit unknown type fails", () -> {
            Game g = game(500, 500, 500, true);
            assertThrows(GameException.class, () -> g.recruit("dragon"));
        });
        test("attack: damage, enemy HP and the Town Center kills the lowest-id soldier", () -> {
            Game g = game(0, 0, 0, true);
            g.getUnits().insert(new Villager(1));
            g.getUnits().insert(new Swordsman(6));
            g.getUnits().insert(new Archer(3));
            int damage = g.attack();
            assertEquals(18, damage);
            assertEquals(82, g.getEnemyHp());
            assertEquals(null, g.getUnits().find(3));
            assertEquals(2, g.getUnits().size());
            assertEquals("Turn 1: attack dealt 18 damage, enemy HP 82", g.getLog().get(0));
            assertEquals("Turn 1: Town Center killed ARCHER #3", g.getLog().get(1));
        });
        test("attack with blacksmith adds 4 per soldier", () -> {
            Game g = new Game(0, 30, 0, 0, 0, 100, true, true);
            g.getUnits().insert(new Swordsman(1));
            g.getUnits().insert(new Swordsman(2));
            assertEquals(28, g.attack());
        });
        test("attack without soldiers fails", () -> {
            Game g = game(0, 0, 0, true);
            g.getUnits().insert(new Villager(1));
            assertThrows(GameException.class, () -> g.attack());
            assertEquals(0, g.getTurn());
        });
        test("victory: enemy HP becomes 0 and no soldier dies", () -> {
            Game g = new Game(0, 30, 0, 0, 0, 15, true, false);
            g.getUnits().insert(new Swordsman(1));
            g.getUnits().insert(new Swordsman(2));
            g.attack();
            assertEquals(0, g.getEnemyHp());
            assertTrue(g.isVictory(), "victory");
            assertTrue(g.isOver(), "game over");
            assertEquals(2, g.getUnits().size());
            assertEquals("Turn 1: VICTORY! Enemy Town Center destroyed", g.getLog().get(1));
        });
        test("no actions are allowed after the game is over", () -> {
            Game g = new Game(0, 30, 500, 500, 500, 5, true, false);
            g.getUnits().insert(new Swordsman(1));
            g.attack();
            assertThrows(GameException.class, () -> g.recruit("villager"));
            assertThrows(GameException.class, () -> g.gather("food"));
        });
        test("raid on turn 5 kills the lowest-id unit when there are fewer than 2 soldiers", () -> {
            Game g = new Game(4, 30, 0, 0, 0, 100, false, false);
            g.getUnits().insert(new Villager(8));
            g.getUnits().insert(new Villager(3));
            g.gather("food");
            assertEquals(5, g.getTurn());
            assertEquals(null, g.getUnits().find(3));
            assertEquals("Turn 5: raid killed VILLAGER #3", g.getLog().get(1));
        });
        test("raid is repelled by 2 soldiers", () -> {
            Game g = new Game(9, 30, 0, 0, 0, 100, true, false);
            g.getUnits().insert(new Villager(1));
            g.getUnits().insert(new Swordsman(2));
            g.getUnits().insert(new Archer(3));
            g.gather("wood");
            assertEquals(3, g.getUnits().size());
            assertEquals("Turn 10: raid repelled", g.getLog().get(1));
        });
        test("defeat when the last turn ends without victory", () -> {
            Game g = new Game(29, 30, 0, 0, 0, 100, false, false);
            g.gather("gold");
            assertTrue(g.isDefeat(), "defeat");
            assertEquals("Turn 30: DEFEAT - out of turns", g.getLog().get(g.getLog().size() - 1));
        });
    }

    // ---------- חלק ה': GameFile ----------

    static final String VALID =
            "# test scenario\n"
            + "TURN 3\n"
            + "MAX_TURNS 30\n"
            + "FOOD 150\n"
            + "\n"
            + "WOOD 100\n"
            + "GOLD 50\n"
            + "ENEMY_HP 250\n"
            + "BUILDING BARRACKS\n"
            + "UNIT 5 VILLAGER\n"
            + "UNIT 2 SWORDSMAN\n"
            + "UNIT 9 ARCHER\n";

    static void fileTests() {
        section("Part E - GameFile");
        test("load a valid file", () -> {
            Game g = GameFile.load(tempFile(VALID));
            assertEquals(3, g.getTurn());
            assertEquals(30, g.getMaxTurns());
            assertEquals(150, g.getFood());
            assertEquals(100, g.getWood());
            assertEquals(50, g.getGold());
            assertEquals(250, g.getEnemyHp());
            assertTrue(g.hasBarracks(), "barracks");
            assertTrue(!g.hasBlacksmith(), "no blacksmith");
            assertEquals("2,5,9", ids(g.getUnits().inOrder()));
            assertEquals("ARCHER", g.getUnits().find(9).getType());
            assertEquals(0, g.getLog().size());
        });
        test("save writes the exact format", () -> {
            Game g = new Game(7, 30, 10, 20, 30, 40, true, true);
            g.getUnits().insert(new Swordsman(4));
            g.getUnits().insert(new Villager(1));
            String path = tempFile("");
            GameFile.save(g, path);
            List<String> lines = Files.readAllLines(Paths.get(path));
            assertEquals(List.of(
                    "# Empire Wars save file",
                    "TURN 7", "MAX_TURNS 30", "FOOD 10", "WOOD 20", "GOLD 30", "ENEMY_HP 40",
                    "BUILDING BARRACKS", "BUILDING BLACKSMITH",
                    "UNIT 1 VILLAGER", "UNIT 4 SWORDSMAN"), lines);
        });
        test("save then load gives the same game", () -> {
            Game g = GameFile.load(tempFile(VALID));
            String path = tempFile("");
            GameFile.save(g, path);
            Game again = GameFile.load(path);
            assertEquals(g.getTurn(), again.getTurn());
            assertEquals(g.getFood(), again.getFood());
            assertEquals(g.hasBarracks(), again.hasBarracks());
            assertEquals(ids(g.getUnits().inOrder()), ids(again.getUnits().inOrder()));
        });
        test("missing file throws IOException", () -> {
            assertThrows(IOException.class, () -> GameFile.load("no/such/file.txt"));
        });
        test("unknown key reports its line number", () -> {
            String text = "TURN 0\nMAX_TURNS 30\nFOOD 1\nWOOD 1\nGOLD 1\nENEMY_HP 1\nCASTLE 1\n";
            GameFileException e = assertThrows(GameFileException.class, () -> GameFile.load(tempFile(text)));
            assertEquals(7, e.getLineNumber());
        });
        test("a number that is not a number reports its line number", () -> {
            String text = "TURN 0\nMAX_TURNS 30\nFOOD lots\nWOOD 1\nGOLD 1\nENEMY_HP 1\n";
            GameFileException e = assertThrows(GameFileException.class, () -> GameFile.load(tempFile(text)));
            assertEquals(3, e.getLineNumber());
        });
        test("missing required key reports line 0", () -> {
            String text = "TURN 0\nMAX_TURNS 30\nFOOD 1\nWOOD 1\nGOLD 1\n";
            GameFileException e = assertThrows(GameFileException.class, () -> GameFile.load(tempFile(text)));
            assertEquals(0, e.getLineNumber());
        });
        test("duplicate unit id reports its line number", () -> {
            String text = VALID + "UNIT 5 ARCHER\n";
            GameFileException e = assertThrows(GameFileException.class, () -> GameFile.load(tempFile(text)));
            assertEquals(13, e.getLineNumber());
        });
    }
}
