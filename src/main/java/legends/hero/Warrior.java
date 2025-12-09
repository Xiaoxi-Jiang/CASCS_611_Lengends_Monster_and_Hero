package legends.hero;

/**
 * Warrior hero specializing in physical strength and agility bonuses.
 * Overrides level up and combat hooks to favor melee damage output.
 */
public class Warrior extends Hero {

    public Warrior() {
        super();
    }

    public Warrior(String name) {
        super(name, 1, 0, 0, 100, 0, 0, 0, 0);
    }

    public Warrior(String name, int mana, int strength, int agility, int dexterity, int gold, int experience) {
        super(name, 1, experience, gold, 100, mana, strength, dexterity, agility);
    }

    // Level-up adjustments tuned for warrior stat growth.
    @Override
    public void levelUp() {
        level += 1;
        maxHealth = (int) Math.round(maxHealth * 1.15);
        maxMana = (int) Math.round(maxMana * 1.05);
        strength = (int) Math.round(strength * 1.2);
        agility = (int) Math.round(agility * 1.15);
        dexterity = (int) Math.round(dexterity * 1.05);
        health = maxHealth;
        mana = maxMana;
    }
}
