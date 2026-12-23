package empire;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/** תפריט הקונסולה של המשחק. [ניתן – אין לשנות] */
public class Main {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== EMPIRE WARS ===");
        System.out.print("Scenario file [scenarios/standard.txt]: ");
        String path = in.hasNextLine() ? in.nextLine().trim() : "";
        if (path.isEmpty()) {
            path = "scenarios/standard.txt";
        }

        Game game;
        try {
            game = GameFile.load(path);
        } catch (IOException | GameFileException e) {
            System.out.println("Cannot load " + path + ": " + e.getMessage());
            return;
        } catch (UnsupportedOperationException e) {
            System.out.println("GameFile.load is not implemented yet. Run tests.PublicTests to check your progress.");
            return;
        }
        System.out.println("Type 'help' for commands.");
        printStatus(game);

        while (true) {
            System.out.print("> ");
            if (!in.hasNextLine()) {
                break;
            }
            String[] words = in.nextLine().trim().split("\\s+");
            String command = words[0].toLowerCase();
            try {
                switch (command) {
                    case "":
                        break;
                    case "help":
                        printHelp();
                        break;
                    case "status":
                        printStatus(game);
                        break;
                    case "units":
                        printUnits(game);
                        break;
                    case "find":
                        requireArgument(words);
                        Unit u = game.getUnits().find(Integer.parseInt(words[1]));
                        System.out.println(u == null ? "No such unit" : u.toString());
                        break;
                    case "history":
                        ArrayList<String> last = game.getLog().getLast(10);
                        if (last.isEmpty()) {
                            System.out.println("No events yet");
                        }
                        for (String event : last) {
                            System.out.println("  " + event);
                        }
                        break;
                    case "gather":
                        requireArgument(words);
                        game.gather(words[1]);
                        afterAction(game);
                        break;
                    case "build":
                        requireArgument(words);
                        game.build(words[1]);
                        afterAction(game);
                        break;
                    case "recruit":
                        requireArgument(words);
                        game.recruit(words[1]);
                        afterAction(game);
                        break;
                    case "attack":
                        game.attack();
                        afterAction(game);
                        break;
                    case "save":
                        requireArgument(words);
                        GameFile.save(game, words[1]);
                        System.out.println("Saved to " + words[1]);
                        break;
                    case "load":
                        requireArgument(words);
                        game = GameFile.load(words[1]);
                        System.out.println("Loaded " + words[1]);
                        printStatus(game);
                        break;
                    case "quit":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Unknown command. Type 'help'.");
                }
            } catch (GameException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: id must be a number");
            } catch (IOException | GameFileException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (UnsupportedOperationException e) {
                System.out.println("Not implemented yet: " + e.getMessage());
            }
        }
    }

    private static void requireArgument(String[] words) throws GameException {
        if (words.length < 2) {
            throw new GameException("This command needs an argument. Type 'help'.");
        }
    }

    /** מדפיס את האירועים של הפעולה האחרונה ואת סיום המשחק אם קרה. */
    private static void afterAction(Game game) {
        String prefix = "Turn " + game.getTurn() + ":";
        ArrayList<String> recent = game.getLog().getLast(4);
        for (String event : recent) {
            if (event.startsWith(prefix)) {
                System.out.println("  " + event);
            }
        }
        if (game.isVictory()) {
            System.out.println("*** VICTORY in " + game.getTurn() + " turns! ***");
        } else if (game.isDefeat()) {
            System.out.println("*** DEFEAT. The enemy still stands with " + game.getEnemyHp() + " HP. ***");
        }
    }

    private static void printStatus(Game game) {
        System.out.println("Turn " + game.getTurn() + "/" + game.getMaxTurns()
                + " | Food " + game.getFood() + " | Wood " + game.getWood() + " | Gold " + game.getGold());
        System.out.println("Units: " + game.getUnits().size() + " (soldiers: " + game.countAttackers() + ")"
                + " | Barracks: " + (game.hasBarracks() ? "yes" : "no")
                + " | Blacksmith: " + (game.hasBlacksmith() ? "yes" : "no")
                + " | Enemy HP: " + game.getEnemyHp());
    }

    private static void printUnits(Game game) {
        ArrayList<Unit> all = game.getUnits().inOrder();
        if (all.isEmpty()) {
            System.out.println("You have no units");
        }
        for (Unit u : all) {
            System.out.println("  " + u);
        }
    }

    private static void printHelp() {
        System.out.println("Actions (each one takes a turn):");
        System.out.println("  gather food|wood|gold      every villager collects 20");
        System.out.println("  build barracks|blacksmith  barracks: 100 wood | blacksmith: 100 wood, 100 gold");
        System.out.println("  recruit villager           50 food");
        System.out.println("  recruit swordsman          60 food, 20 gold (attack 10, needs barracks)");
        System.out.println("  recruit archer             40 wood, 30 gold (attack 8, needs barracks)");
        System.out.println("  attack                     all soldiers attack the enemy Town Center");
        System.out.println("Free commands:");
        System.out.println("  status | units | find <id> | history | save <file> | load <file> | help | quit");
    }
}
