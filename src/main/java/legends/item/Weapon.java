package legends.item;

import legends.hero.Hero;

/**
 * Weapon item providing bonus damage and hand requirements.
 */
public class Weapon extends Item {

    private int damage;
    private int handsRequired;
    private int durability;
    private int maxDurability = 20;

    public Weapon() {
        super();
        this.durability = maxDurability;
    }

    public Weapon(String name, int price, int requiredLevel, String description, int damage, int handsRequired) {
        super(name, price, requiredLevel, description);
        this.damage = damage;
        this.handsRequired = handsRequired;
        this.durability = maxDurability;
    }

    // Assign weapon to a hero's loadout.
    @Override
    public void applyTo(Hero hero) {
        equip(hero);
    }

    // Equip this weapon on a hero if requirements are met.
    public void equip(Hero hero) {
        if (hero != null) {
            hero.equipWeapon(this);
        }
    }

    public int getDamage() {
        return damage;
    }

    public int getHandsRequired() {
        return handsRequired;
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
