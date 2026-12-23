package empire;

/**
 * יחידה בממלכה. [ניתן – אין לשנות]
 * לכל יחידה יש מזהה ייחודי (מספר שלם חיובי) ועלות גיוס.
 */
public abstract class Unit {
    private final int id;

    protected Unit(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("Unit id must be positive: " + id);
        }
        this.id = id;
    }

    public int getId() {
        return id;
    }

    /** שם הסוג באותיות גדולות, למשל "VILLAGER". */
    public abstract String getType();

    public abstract int getFoodCost();

    public abstract int getWoodCost();

    public abstract int getGoldCost();

    /** למשל: "VILLAGER #5" */
    @Override
    public String toString() {
        return getType() + " #" + id;
    }

    /**
     * יוצר יחידה לפי שם הסוג (ללא תלות ברישיות).
     * @return יחידה חדשה, או null אם הסוג אינו מוכר
     */
    public static Unit create(String type, int id) {
        switch (type.toUpperCase()) {
            case "VILLAGER":
                return new Villager(id);
            case "SWORDSMAN":
                return new Swordsman(id);
            case "ARCHER":
                return new Archer(id);
            default:
                return null;
        }
    }
}
