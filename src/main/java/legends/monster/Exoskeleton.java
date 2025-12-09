package legends.monster;

/**
 * Exoskeleton monster that excels at defense and durability.
 */
public class Exoskeleton extends Monster {

    public Exoskeleton() {
        super();
    }

    public Exoskeleton(String name, int level) {
        super(name, level, 0, 0, 0, 0.0);
    }

    public Exoskeleton(String name, int level, int baseDamage, int defense, double dodgeChance) {
        super(name, level, level * 100, baseDamage, defense, dodgeChance);
    }

    @Override
    public void attack(legends.hero.Hero target) {
        super.attack(target);
    }
}
