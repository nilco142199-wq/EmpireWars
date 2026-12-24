package empire;

/**
 * מצב המשחק וכל הפעולות שלו.
 *
 * כל פעולה שמצליחה (gather, build, recruit, attack) מתבצעת בתור T = getTurn() + 1:
 * היא משנה את המצב, כותבת את האירועים שלה ליומן עם המספר T, ואז קוראת ל-endTurn().
 * פעולה שזורקת GameException לא משנה כלום (גם לא את היומן ולא את מספר התור).
 */
public class Game {

    public static final int RAID_INTERVAL = 5;
    public static final int DEFENDERS_NEEDED = 2;
    public static final int BLACKSMITH_BONUS = 4;
    public static final int BARRACKS_WOOD = 100;
    public static final int BLACKSMITH_WOOD = 100;
    public static final int BLACKSMITH_GOLD = 100;

    private int turn;
    private final int maxTurns;
    private int food;
    private int wood;
    private int gold;
    private int enemyHp;
    private boolean hasBarracks;
    private boolean hasBlacksmith;
    private final UnitTree units = new UnitTree();
    private final EventLog log = new EventLog();

    public Game(int turn, int maxTurns, int food, int wood, int gold, int enemyHp,
                boolean hasBarracks, boolean hasBlacksmith) {
        this.turn = turn;
        this.maxTurns = maxTurns;
        this.food = food;
        this.wood = wood;
        this.gold = gold;
        this.enemyHp = enemyHp;
        this.hasBarracks = hasBarracks;
        this.hasBlacksmith = hasBlacksmith;
    }

    // ---------- getters [ניתן] ----------

    public int getTurn()        { return turn; }
    public int getMaxTurns()    { return maxTurns; }
    public int getFood()        { return food; }
    public int getWood()        { return wood; }
    public int getGold()        { return gold; }
    public int getEnemyHp()     { return enemyHp; }
    public boolean hasBarracks()   { return hasBarracks; }
    public boolean hasBlacksmith() { return hasBlacksmith; }
    public UnitTree getUnits()  { return units; }
    public EventLog getLog()    { return log; }

    /** ניצחון: הטאון סנטר של האויב הושמד. */
    public boolean isVictory() {
        return enemyHp == 0;
    }

    /** הפסד: אין ניצחון והגענו למספר התורות המקסימלי. */
    public boolean isDefeat() {
        return !isVictory() && turn >= maxTurns;
    }

    public boolean isOver() {
        return isVictory() || isDefeat();
    }

    /** [ניתן] מספר היחידות שמממשות Attacker. */
    public int countAttackers() {
        int count = 0;
        for (Unit u : units.inOrder()) {
            if (u instanceof Attacker) {
                count++;
            }
        }
        return count;
    }

    // ---------- פעולות שניתנות כדוגמה [ניתן] ----------

    /**
     * איסוף: כל Gatherer מוסיף getGatherAmount() מהמשאב שנבחר (FOOD / WOOD / GOLD).
     * מותר גם כשאין כפריים (נאסף 0, והתור עדיין עובר).
     */
    public void gather(String resource) throws GameException {
        requireNotOver();
        String r = resource.toUpperCase();
        if (!r.equals("FOOD") && !r.equals("WOOD") && !r.equals("GOLD")) {
            throw new GameException("Unknown resource: " + resource);
        }
        int amount = 0;
        for (Unit u : units.inOrder()) {
            if (u instanceof Gatherer) {
                amount += ((Gatherer) u).getGatherAmount();
            }
        }
        if (r.equals("FOOD")) {
            food += amount;
        } else if (r.equals("WOOD")) {
            wood += amount;
        } else {
            gold += amount;
        }
        log.add("Turn " + (turn + 1) + ": gathered " + amount + " " + r.toLowerCase());
        endTurn();
    }

    /** בנייה: BARRACKS (100 עץ) או BLACKSMITH (100 עץ, 100 זהב). כל מבנה פעם אחת בלבד. */
    public void build(String building) throws GameException {
        requireNotOver();
        String b = building.toUpperCase();
        if (b.equals("BARRACKS")) {
            if (hasBarracks) {
                throw new GameException("Barracks already built");
            }
            if (wood < BARRACKS_WOOD) {
                throw new GameException("Not enough resources");
            }
            wood -= BARRACKS_WOOD;
            hasBarracks = true;
        } else if (b.equals("BLACKSMITH")) {
            if (hasBlacksmith) {
                throw new GameException("Blacksmith already built");
            }
            if (wood < BLACKSMITH_WOOD || gold < BLACKSMITH_GOLD) {
                throw new GameException("Not enough resources");
            }
            wood -= BLACKSMITH_WOOD;
            gold -= BLACKSMITH_GOLD;
            hasBlacksmith = true;
        } else {
            throw new GameException("Unknown building: " + building);
        }
        log.add("Turn " + (turn + 1) + ": built " + b);
        endTurn();
    }

    // ---------- פעולות לממש ----------

    /**
     * גיוס יחידה חדשה מסוג type (VILLAGER / SWORDSMAN / ARCHER, ללא תלות ברישיות).
     * המזהה של היחידה החדשה: maxId() + 1 (או 1 אם אין יחידות).
     * סדר הבדיקות: משחק נגמר → סוג לא מוכר → לוחם בלי BARRACKS → אין מספיק משאבים.
     * @return היחידה שגויסה
     */
    public Unit recruit(String type) throws GameException {
        requireNotOver();
        Unit unit = Unit.create(type, units.maxId() + 1);
        if (unit == null) {
            throw new GameException("Unknown unit type: " + type);
        }
        if (unit instanceof Attacker && !hasBarracks) {
            throw new GameException("Barracks required");
        }
        if (food < unit.getFoodCost() || wood < unit.getWoodCost() || gold < unit.getGoldCost()) {
            throw new GameException("Not enough resources");
        }
        food -= unit.getFoodCost();
        wood -= unit.getWoodCost();
        gold -= unit.getGoldCost();
        units.insert(unit);
        log.add("Turn " + (turn + 1) + ": recruited " + unit);
        endTurn();
        return unit;
    }

    /**
     * התקפה על הטאון סנטר של האויב.
     * נזק = סכום (getAttackPower() + בונוס נפחייה) על כל ה-Attackers.
     * אם האויב לא הושמד – הטאון סנטר הורג את ה-Attacker עם המזהה הקטן ביותר.
     * @return הנזק שנגרם
     */
    public int attack() throws GameException {
        requireNotOver();
        if (countAttackers() == 0) {
            throw new GameException("No soldiers to attack with");
        }
        int damage = 0;
        for (Unit u : units.inOrder()) {
            if (u instanceof Attacker) {
                damage += ((Attacker) u).getAttackPower();
                if (hasBlacksmith) {
                    damage += BLACKSMITH_BONUS;
                }
            }
        }
        enemyHp = Math.max(0, enemyHp - damage);
        log.add("Turn " + (turn + 1) + ": attack dealt " + damage + " damage, enemy HP " + enemyHp);
        if (isVictory()) {
            log.add("Turn " + (turn + 1) + ": VICTORY! Enemy Town Center destroyed");
        } else {
            for (Unit u : units.inOrder()) {
                if (u instanceof Attacker) {
                    units.remove(u.getId());
                    log.add("Turn " + (turn + 1) + ": Town Center killed " + u);
                    break;
                }
            }
        }
        endTurn();
        return damage;
    }

    /**
     * סוף תור: מגדיל את turn ב-1. אם אין ניצחון:
     *  - אם turn מתחלק ב-RAID_INTERVAL – פשיטה.
     *  - אחר כך, אם turn >= maxTurns – הפסד.
     */
    private void endTurn() {
        turn++;
        if (isVictory()) {
            return;
        }
        if (turn % RAID_INTERVAL == 0) {
            raid();
        }
        if (isDefeat()) {
            log.add("Turn " + turn + ": DEFEAT - out of turns");
        }
    }

    /** פשיטה של האויב – ראו את הכללים במסמך המטלה. */
    private void raid() {
        if (countAttackers() >= DEFENDERS_NEEDED) {
            log.add("Turn " + turn + ": raid repelled");
        } else if (units.isEmpty()) {
            log.add("Turn " + turn + ": raid found no units");
        } else {
            Unit killed = units.remove(units.minId());
            log.add("Turn " + turn + ": raid killed " + killed);
        }
    }

    private void requireNotOver() throws GameException {
        if (isOver()) {
            throw new GameException("The game is over");
        }
    }
}
