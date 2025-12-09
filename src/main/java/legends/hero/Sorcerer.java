package legends.hero;

/**
 * Sorcerer hero who favors mana and dexterity for powerful spell casting.
 */
public class Sorcerer extends Hero {

    public Sorcerer() {
        super();
    }

    public Sorcerer(String name) {
        super(name, 1, 0, 0, 100, 0, 0, 0, 0);
    }

    public Sorcerer(String name, int mana, int strength, int agility, int dexterity, int gold, int experience) {
        super(name, 1, experience, gold, 100, mana, strength, dexterity, agility);
    }

    // Level-up adjustments tuned for sorcerer stat growth.
    @Override
    public void levelUp() {
        level += 1;
        maxHealth = (int) Math.round(maxHealth * 1.08);
        maxMana = (int) Math.round(maxMana * 1.2);
        strength = (int) Math.round(strength * 1.05);
        agility = (int) Math.round(agility * 1.1);
        dexterity = (int) Math.round(dexterity * 1.2);
        health = maxHealth;
        mana = maxMana;
    }
}
