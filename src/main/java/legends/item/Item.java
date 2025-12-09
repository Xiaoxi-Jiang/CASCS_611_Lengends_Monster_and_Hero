package legends.item;

import legends.hero.Hero;

/**
 * Base purchasable entity that heroes can own or consume.
 */
public abstract class Item {

    protected String name;
    protected int price;
    protected int requiredLevel;
    protected String description;

    protected Item() {
    }

    protected Item(String name, int price, int requiredLevel, String description) {
        this.name = name;
        this.price = price;
        this.requiredLevel = requiredLevel;
        this.description = description;
    }

    // Hook for applying item effects when used by a hero.
    public abstract void applyTo(Hero hero);

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public String getDescription() {
        return description;
    }
}
