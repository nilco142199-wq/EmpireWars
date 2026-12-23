package empire;


public class Archer extends Unit implements Attacker {

    public Archer(int id) {
        super(id);
    }

    @Override
    public String getType() {
        return "ARCHER";
    }

    @Override
    public int getFoodCost() {
        return 0;
    }

    @Override
    public int getWoodCost() {
        return 40;
    }

    @Override
    public int getGoldCost() {
        return 30;
    }

    @Override
    public int getAttackPower() {
        return 8;
    }
}
