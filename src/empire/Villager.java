package empire;

/** כפרי: אוסף משאבים, לא תוקף. [ניתן – אין לשנות] */
public class Villager extends Unit implements Gatherer {

    public Villager(int id) {
        super(id);
    }

    @Override
    public String getType() {
        return "VILLAGER";
    }

    @Override
    public int getFoodCost() {
        return 50;
    }

    @Override
    public int getWoodCost() {
        return 0;
    }

    @Override
    public int getGoldCost() {
        return 0;
    }

    @Override
    public int getGatherAmount() {
        return 20;
    }
}
