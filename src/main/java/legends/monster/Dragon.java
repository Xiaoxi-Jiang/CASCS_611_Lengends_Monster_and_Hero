package legends.monster;

/**
 * Dragon monster with high damage output and potential elemental effects.
 */
public class Dragon extends Monster {

    public Dragon() {
        super();
    }

    public Dragon(String name, int level) {
        super(name, level, 0, 0, 0, 0.0);
    }

    public Dragon(String name, int level, int baseDamage, int defense, double dodgeChance) {
        super(name, level, level * 100, baseDamage, defense, dodgeChance);
    }

    @Override
    public void attack(legends.hero.Hero target) {
        super.attack(target);
    }
}
