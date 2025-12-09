package legends.item;

import legends.hero.Hero;

/**
 * Armor item reducing incoming damage when equipped by a hero.
 */
public class Armor extends Item {

    private int damageReduction;
    private int durability;
    private int maxDurability = 20;

    public Armor() {
        super();
        this.durability = maxDurability;
    }

    public Armor(String name, int price, int requiredLevel, String description, int damageReduction) {
        super(name, price, requiredLevel, description);
        this.damageReduction = damageReduction;
        this.durability = maxDurability;
    }

    // Assign armor to a hero's loadout.
    @Override
    public void applyTo(Hero hero) {
        equip(hero);
    }

    // Equip this armor on a hero if requirements are met.
    public void equip(Hero hero) {
        if (hero != null) {
            hero.equipArmor(this);
        }
    }

    public int getDamageReduction() {
        return damageReduction;
    }

    public int getDurability() {
        return durability;
    }

    public int getMaxDurability() {
        return maxDurability;
    }

    public void reduceDurability(int amount) {
        durability = Math.max(0, durability - amount);
    }

    public boolean isBroken() {
        return durability <= 0;
    }

    public void resetDurability() {
        durability = maxDurability;
    }
}
