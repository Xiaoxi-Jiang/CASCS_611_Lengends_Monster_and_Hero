package legends.hero;

/**
 * Paladin hero blending survivability and offense with balanced attributes.
 */
public class Paladin extends Hero {

    public Paladin() {
        super();
    }

    public Paladin(String name) {
        super(name, 1, 0, 0, 100, 0, 0, 0, 0);
    }

    public Paladin(String name, int mana, int strength, int agility, int dexterity, int gold, int experience) {
        super(name, 1, experience, gold, 100, mana, strength, dexterity, agility);
    }

    // Level-up adjustments tuned for paladin stat growth.
    @Override
    public void levelUp() {
        level += 1;
        maxHealth = (int) Math.round(maxHealth * 1.12);
        maxMana = (int) Math.round(maxMana * 1.08);
        strength = (int) Math.round(strength * 1.15);
        agility = (int) Math.round(agility * 1.05);
        dexterity = (int) Math.round(dexterity * 1.15);
        health = maxHealth;
        mana = maxMana;
    }
}
