package legends.inventory;

import java.util.List;
import legends.item.Armor;
import legends.item.Item;
import legends.item.Potion;
import legends.item.Spell;
import legends.item.Weapon;

/**
 * Collection of items owned by a hero, providing add/remove helpers and lookups.
 */
public class Inventory {

    private int capacity;
    private List<Weapon> weapons;
    private List<Armor> armors;
    private List<Potion> potions;
    private List<Spell> spells;
    private List<Item> miscItems;

    public Inventory() {
        this(0);
    }

    public Inventory(int capacity) {
        this.capacity = capacity;
        this.weapons = new java.util.ArrayList<>();
        this.armors = new java.util.ArrayList<>();
        this.potions = new java.util.ArrayList<>();
        this.spells = new java.util.ArrayList<>();
        this.miscItems = new java.util.ArrayList<>();
    }

    // Add any item to the appropriate bucket if capacity allows.
    public void addItem(Item item) {
        if (item == null) {
            return;
        }
        if (capacity > 0 && totalSize() >= capacity) {
            return;
        }
        if (item instanceof Weapon) {
            weapons.add((Weapon) item);
        } else if (item instanceof Armor) {
            armors.add((Armor) item);
        } else if (item instanceof Potion) {
            potions.add((Potion) item);
        } else if (item instanceof Spell) {
            spells.add((Spell) item);
        } else {
            miscItems.add(item);
        }
    }

    // Remove an item from the inventory lists.
    public void removeItem(Item item) {
        if (item == null) {
            return;
        }
        weapons.remove(item);
        armors.remove(item);
        potions.remove(item);
        spells.remove(item);
        miscItems.remove(item);
    }

    public boolean hasItem(Item item) {
        if (item == null) {
            return false;
        }
        return weapons.contains(item) || armors.contains(item) || potions.contains(item) || spells.contains(item) || miscItems.contains(item);
    }

    public List<Weapon> getWeapons() {
        return weapons;
    }

    public List<Armor> getArmors() {
        return armors;
    }

    public List<Potion> getPotions() {
        return potions;
    }

    public List<Spell> getSpells() {
        return spells;
    }

    public List<Item> getMiscItems() {
        return miscItems;
    }

    private int totalSize() {
        return weapons.size() + armors.size() + potions.size() + spells.size() + miscItems.size();
    }
}
