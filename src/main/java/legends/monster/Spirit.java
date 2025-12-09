package legends.monster;

/**
 * Spirit monster leveraging dodge chance and debuffs during combat.
 */
public class Spirit extends Monster {

    public Spirit() {
        super();
    }

    public Spirit(String name, int level) {
        super(name, level, 0, 0, 0, 0.0);
    }

    public Spirit(String name, int level, int baseDamage, int defense, double dodgeChance) {
        super(name, level, level * 100, baseDamage, defense, dodgeChance);
    }

    @Override
    public void attack(legends.hero.Hero target) {
        super.attack(target);
    }
}
