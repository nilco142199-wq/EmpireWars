package tests;

import empire.*;

import static tests.TestKit.*;

public class MyTests {

    public static void main(String[] args) {
        unitTreeTests();
        gameTests();
        logAndFileTests();
        summary();
    }

    static void unitTreeTests() {
        section("My tests - UnitTree");
        test("remove root when the replacement is its right child", () -> {
            UnitTree tree = new UnitTree();
            tree.insert(new Villager(5));
            tree.insert(new Villager(2));
            tree.insert(new Villager(8));
            tree.remove(5);
            assertEquals(8, tree.getRootId());
            assertEquals(2, tree.size());
        });
        test("remove the only unit leaves an empty tree", () -> {
            UnitTree tree = new UnitTree();
            tree.insert(new Villager(5));
            tree.remove(5);
            assertEquals(0, tree.size());
            assertTrue(tree.isEmpty(), "tree is empty");
            assertEquals(0, tree.getRootId());
        });
    }

    static void gameTests() {
        section("My tests - Game");
        test("victory on the last turn is not a defeat", () -> {
            Game game = new Game(29, 30, 0, 0, 0, 10, true, false);
            game.getUnits().insert(new Swordsman(1));
            game.attack();
            assertTrue(game.isVictory(), "victory");
            assertTrue(!game.isDefeat(), "not a defeat");
        });
        test("new unit id is based on the current maximum", () -> {
            Game game = new Game(0, 30, 100, 0, 0, 50, false, false);
            game.getUnits().insert(new Villager(2));
            game.getUnits().insert(new Villager(9));
            game.getUnits().remove(9);
            Unit unit = game.recruit("villager");
            assertEquals(3, unit.getId());
        });
        test("raid kills the lowest id even when it is the only soldier", () -> {
            Game game = new Game(4, 30, 0, 0, 0, 50, true, false);
            game.getUnits().insert(new Swordsman(1));
            game.getUnits().insert(new Villager(2));
            game.gather("food");
            assertEquals(null, game.getUnits().find(1));
            assertEquals(1, game.getUnits().size());
            assertEquals("Turn 5: raid killed SWORDSMAN #1", game.getLog().get(1));
        });
    }

    static void logAndFileTests() {
        section("My tests - EventLog and GameFile");
        test("getLast with a negative number returns an empty list", () -> {
            EventLog log = new EventLog();
            log.add("a");
            log.add("b");
            assertEquals(0, log.getLast(-1).size());
            assertEquals(2, log.size());
        });
        test("a won game can be saved and loaded", () -> {
            Game game = new Game(12, 30, 0, 0, 0, 0, true, false);
            String path = tempFile("");
            GameFile.save(game, path);
            Game loaded = GameFile.load(path);
            assertEquals(12, loaded.getTurn());
            assertTrue(loaded.isVictory(), "still a victory");
        });
        test("lowercase unit type in a file reports its line number", () -> {
            String text = "TURN 0\nMAX_TURNS 30\nFOOD 1\nWOOD 1\nGOLD 1\nENEMY_HP 1\nUNIT 1 villager\n";
            String path = tempFile(text);
            GameFileException e = assertThrows(GameFileException.class, () -> GameFile.load(path));
            assertEquals(7, e.getLineNumber());
        });
    }
}