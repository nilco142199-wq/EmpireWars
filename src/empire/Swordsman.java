package empire;

/** סייף: לוחם חזק שעולה מזון וזהב. [ניתן – אין לשנות. השתמשו בו כדוגמה ל-Archer] */
public class Swordsman extends Unit implements Attacker {

    public Swordsman(int id) {
        super(id);
    }

    @Override
    public String getType() {
        return "SWORDSMAN";
    }

    @Override
    public int getFoodCost() {
        return 60;
    }

    @Override
    public int getWoodCost() {
        return 0;
    }

    @Override
    public int getGoldCost() {
        return 20;
    }

    @Override
    public int getAttackPower() {
        return 10;
    }
}
